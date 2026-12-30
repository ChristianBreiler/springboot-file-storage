package com.example.springbootfilestorage.service;

import com.example.springbootfilestorage.dao.FileTextcontent;
import com.example.springbootfilestorage.dao.Filetype;
import com.example.springbootfilestorage.dao.Folder;
import com.example.springbootfilestorage.dao.UploadedFile;
import com.example.springbootfilestorage.dto.MoveFileDto;
import com.example.springbootfilestorage.dto.file.CreateFileDTO;
import com.example.springbootfilestorage.dto.file.RenameFileDTO;
import com.example.springbootfilestorage.dto.file.UploadedFileDTO;
import com.example.springbootfilestorage.dto.folder.FolderDTO;
import com.example.springbootfilestorage.dto.mappers.FolderDTOMapper;
import com.example.springbootfilestorage.dto.mappers.MetaDataDTOPMapper;
import com.example.springbootfilestorage.dto.mappers.UploadFileDTOMapper;
import com.example.springbootfilestorage.dto.metadata.MetaDataDTO;
import com.example.springbootfilestorage.exception_handling.exceptions.ResourceNotFoundException;
import com.example.springbootfilestorage.repository.FileRepository;
import com.example.springbootfilestorage.repository.FolderRepository;
import com.example.springbootfilestorage.security.dao.User;
import com.example.springbootfilestorage.security.usercontext.UserContext;
import org.springframework.core.io.FileSystemResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

@Service
public class FileService {

    private final FileRepository fileRepository;
    private final FolderService folderService;
    private final FolderRepository folderRepository;
    private final SystemService systemService;
    private final UserContext userContext;
    private final UploadFileDTOMapper uploadFileDTOMapper;
    private final FolderDTOMapper folderDTOMapper;
    private final MetaDataDTOPMapper metaDataDTOPMapper;
    private final DeleteFileService deleteFileService;
    private final FileTextcontentService fileTextcontentService;
    private final List<Filetype> fileTypesForExtraction = FileTextcontent.fileTypesForExtraction();

    public FileService(FileRepository fileRepository, FolderService folderService, FolderRepository folderRepository,
                       SystemService systemService, UserContext userContext, UploadFileDTOMapper uploadFileDTOMapper,
                       FolderDTOMapper folderDTOMapper, MetaDataDTOPMapper metaDataDTOPMapper, DeleteFileService deleteFileService,
                       FileTextcontentService fileTextcontentService) {
        this.fileRepository = fileRepository;
        this.folderService = folderService;
        this.folderRepository = folderRepository;
        this.systemService = systemService;
        this.userContext = userContext;
        this.uploadFileDTOMapper = uploadFileDTOMapper;
        this.folderDTOMapper = folderDTOMapper;
        this.metaDataDTOPMapper = metaDataDTOPMapper;
        this.deleteFileService = deleteFileService;
        this.fileTextcontentService = fileTextcontentService;
    }

    public List<UploadedFileDTO> saveFile(CreateFileDTO createFileDTO, UUID folderUuid) {
        User user = userContext.getAuthenticatedUser();

        Folder targetFolder = resolveTargetFolder(createFileDTO.folderName(), folderUuid, user);

        return createFileDTO.files().stream()
                .map(file -> processAndSaveFile(file, targetFolder, folderUuid, user))
                .map(uploadFileDTOMapper)
                .toList();
    }

    public List<UploadedFileDTO> findAllDeletedFiles() {
        return fileRepository.findAllDeletedFiles(userContext.getAuthenticatedUser())
                .stream()
                .map(uploadFileDTOMapper)
                .toList();
    }

    public boolean deleteFile(UUID uuid) {
        UploadedFile file = findByUuid(uuid);
        if (file == null) return false;

        file.setDeleted(true);
        file.setDeletedAt(LocalDate.now());

        try {
            fileRepository.save(file);
        } catch (Exception e) {
            return false;
        }
        return true;
    }

    public UploadedFileDTO restoreFile(UUID uuid) {
        UploadedFile file = getByUuid(uuid);

        file.setDeleted(false);
        file.setDeletedAt(null);
        fileRepository.save(file);
        return uploadFileDTOMapper.apply(file);
    }

    public boolean deleteFilePermanently(UUID uuid) {
        UploadedFile file = findByUuid(uuid);
        return file != null && deleteFileService.delete(file);
    }

    public List<UploadedFileDTO> searchFilesByName(String searchTerm) {
        List<UploadedFile> filesByName =
                fileRepository.findByName(searchTerm, userContext.getAuthenticatedUser())
                .stream()
                .toList();
        List<UploadedFile> filesByTextContent =
                fileRepository.findByTextcontent(
                                searchTerm,
                                filesByName.stream().map(UploadedFile::getUuid).toList(),
                                userContext.getAuthenticatedUser())
                .stream()
                .toList();
        return Stream.concat(filesByName.stream(), filesByTextContent.stream())
                .map(uploadFileDTOMapper)
                .toList();
    }

    // File with the same name in the folder already exists
    public boolean fileExists(String name, UUID folderUuid) {
        return fileRepository.findByNameAndFolderUuid(name, folderUuid) != null;
    }

    public void saveProfilePic(MultipartFile file) {
        if (file.isEmpty()) return;

        UploadedFile uploadedFile = new UploadedFile();

        String originalName = file.getOriginalFilename();
        if (originalName == null) throw new IllegalArgumentException("File name is null");
        String storedName = generateUniqueFileName(originalName);

        uploadedFile.setOriginalFilename(originalName);
        uploadedFile.setStoredName(storedName);
        uploadedFile.setSize(file.getSize());

        User user = userContext.getAuthenticatedUser();
        uploadedFile.setOwner(user);

        Filetype filetype = getFileType(file.getOriginalFilename());
        if (filetype == null) return;
        uploadedFile.setFiletype(filetype);

        fileRepository.save(uploadedFile);
    }

    public FolderDTO moveFileToFolder(MoveFileDto moveFileDto) {
        UploadedFile file = getByUuid(moveFileDto.fileUuid());
        Folder folder = moveFileDto.folderUuid() != null ? folderService.findByUuid(moveFileDto.folderUuid()) : null;
        Folder originalFolder = file.getFolder();
        file.setFolder(folder);
        fileRepository.save(file);
        // Return the original folder to update the UI
        if (originalFolder == null) {
            // In case the file was originally in the home folder, update the home folder
            User currentUser = userContext.getAuthenticatedUser();
            List<Folder> folders = folderRepository.findAllFoldersWithNoParents(currentUser);
            List<UploadedFile> subfolderIds = fileRepository.findAllFilesWithNoFolder(currentUser);
            Folder homeFolder = new Folder();
            homeFolder.setOwner(currentUser);
            homeFolder.setParent(null);
            homeFolder.setSubfolders(folders);
            homeFolder.setFiles(subfolderIds);
            return folderDTOMapper.apply(homeFolder);
        } else
            return folderDTOMapper.apply(originalFolder);
    }

    public UploadedFileDTO renameFile(UUID uuid, RenameFileDTO renameFileDTO) {
        UploadedFile file = getByUuid(uuid);
        file.setOriginalFilename(renameFileDTO.newFileName() + '.' + renameFileDTO.fileType().toLowerCase());
        fileRepository.save(file);
        return uploadFileDTOMapper.apply(file);
    }

    /**
     * Retrieves a paginated list of uploaded files for the currently authenticated user.
     *
     * @param pageable pagination and sorting information to apply when retrieving uploaded files
     * @return a page of uploaded file DTOs belonging to the currently authenticated user
     */
    public Page<UploadedFileDTO> findAll(Pageable pageable) {
        return fileRepository
                .findFilesPage(userContext.getAuthenticatedUser(), pageable)
                .map(uploadFileDTOMapper);
    }

    public UploadedFileDTO findDTOByUuid(UUID uuid) {
        return uploadFileDTOMapper.apply(findByUuid(uuid));
    }

    public UploadedFile findByUuid(UUID uuid) {
        return fileRepository.findByUuidAndOwner(uuid, userContext.getAuthenticatedUser()).orElse(null);
    }

    private UploadedFile getByUuid(UUID uuid) {
        return fileRepository.findByUuidAndOwner(uuid, userContext.getAuthenticatedUser())
                .orElseThrow(() -> new ResourceNotFoundException("File not found"));
    }

    public int deleteAllDeletedFiles() {
        return (int) fileRepository.findAllDeletedFiles(userContext.getAuthenticatedUser())
                .stream()
                .map(UploadedFile::getUuid)
                .filter(this::deleteFilePermanently)
                .count();
    }

    public MetaDataDTO getMetaData(UUID uuid) {
        UploadedFile file = findByUuid(uuid);
        if (file == null) throw new ResourceNotFoundException("File not found");
        return metaDataDTOPMapper.apply(file);
    }

    public void deleteHomeFilesForUser(User user) {
        fileRepository.findAllFiles(user).forEach(deleteFileService::delete);
    }

    public Filetype getFileType(String fileName) {
        if (fileName == null) return null;
        String[] split = fileName.split("\\.");
        if (split.length < 2) return null;
        String extension = split[split.length - 1];
        return switch (extension.toLowerCase()) {
            case "pdf" -> Filetype.PDF;
            case "png", "jpg", "jpeg" -> Filetype.PNG;
            case "mp3" -> Filetype.MP3;
            default -> null;
        };
    }

    public void saveFileFromBytes(String name, byte[] content, UUID folderUuid) {
        // Just quietly return here
        if (name.isEmpty() || content.length == 0) return;

        Folder folder = folderUuid != null ? folderService.findByUuid(folderUuid) : null;
        if (fileExists(name, folderUuid)) return;

        Filetype filetype = getFileType(name);
        if (filetype == null) return;

        String storedName = generateUniqueFileName(name);
        User user = userContext.getAuthenticatedUser();
        Path filePath = systemService.userFolder(user).resolve(storedName);
        try {
            Files.write(filePath, content);
        } catch (IOException e) {
            return;
        }
        UploadedFile uploadedFile = new UploadedFile();
        uploadedFile.setOriginalFilename(name);
        uploadedFile.setStoredName(storedName);
        uploadedFile.setSize((long) content.length);
        uploadedFile.setOwner(user);
        uploadedFile.setStoragePath(filePath.toString());
        uploadedFile.setFiletype(filetype);
        uploadedFile.setDeleted(false);

        uploadedFile.setFolder(folder);
        if (fileTypesForExtraction.contains(filetype)) {
            uploadedFile.setFileTextcontent(fileTextcontentService.create(new FileSystemResource(filePath)));
        }
        fileRepository.save(uploadedFile);
    }

    public void deleteFilesToBeDeleted(LocalDate threshold) {
        fileRepository.findAllByDeletedTrueAndDeletedAtBefore(threshold).forEach(file -> {
            // TODO: Just ignores unsuccessfully deleted files for now -> fix later
            deleteFileService.deleteFileOnMachine(file);
            fileRepository.delete(file);
        });
    }

    private Folder resolveTargetFolder(String folderName, UUID folderUuid, User user) {
        // Look the folder up before anything is stored, so uploads into folders of others are rejected early
        Folder parent = folderUuid != null ? folderService.findByUuid(folderUuid) : null;
        if (folderName == null || folderName.trim().isEmpty()) {
            return parent;
        }

        Folder folder = new Folder();
        folder.setName(folderName.trim());
        folder.setOwner(user);

        folder.setParent(parent);

        return folderRepository.save(folder);
    }

    private UploadedFile processAndSaveFile(MultipartFile file, Folder folder, UUID folderUuid, User user) {
        String originalName = file.getOriginalFilename();
        if (originalName == null || file.isEmpty()) {
            throw new IllegalArgumentException("File name is missing or file is empty");
        }

        if (fileExists(originalName, folderUuid)) {
            throw new IllegalArgumentException("File '" + originalName + "' already exists");
        }

        Filetype filetype = getFileType(file.getOriginalFilename());
        if (filetype == null) {
            throw new IllegalArgumentException("Unsupported or invalid file type for " + originalName);
        }

        String storedName = generateUniqueFileName(originalName);
        Path filePath = systemService.userFolder(user).resolve(storedName);

        try {
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new RuntimeException("Failed to store file " + originalName + " on disk", e);
        }

        UploadedFile uploadedFile = new UploadedFile();
        uploadedFile.setOriginalFilename(originalName);
        uploadedFile.setStoredName(storedName);
        uploadedFile.setSize(file.getSize());
        uploadedFile.setOwner(user);
        uploadedFile.setStoragePath(filePath.toString());
        uploadedFile.setFiletype(filetype);
        uploadedFile.setDeleted(false);

        uploadedFile.setFolder(folder);
        if (fileTypesForExtraction.contains(filetype)) {
            uploadedFile.setFileTextcontent(fileTextcontentService.create(new FileSystemResource(filePath)));
        }
        return fileRepository.save(uploadedFile);
    }

    private String generateUniqueFileName(String originalFilename) {
        // Rename the file when storing it on the server to avoid name conflicts
        String extension = "";
        int dotIndex = originalFilename.lastIndexOf('.');
        if (dotIndex > 0) extension = originalFilename.substring(dotIndex);

        return UUID.randomUUID().toString() + extension;
    }
}
