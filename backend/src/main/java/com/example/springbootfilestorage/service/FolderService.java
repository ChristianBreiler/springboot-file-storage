package com.example.springbootfilestorage.service;

import com.example.springbootfilestorage.dao.Color;
import com.example.springbootfilestorage.dao.Folder;
import com.example.springbootfilestorage.dao.UploadedFile;
import com.example.springbootfilestorage.dto.MoveFolderDto;
import com.example.springbootfilestorage.dto.folder.ChangeColorDTO;
import com.example.springbootfilestorage.dto.folder.CreateFolderDTO;
import com.example.springbootfilestorage.dto.folder.FolderDTO;
import com.example.springbootfilestorage.dto.folder.RenameFolderDTO;
import com.example.springbootfilestorage.dto.mappers.FolderDTOMapper;
import com.example.springbootfilestorage.dto.summary.FolderSummaryDTO;
import com.example.springbootfilestorage.exception_handling.exceptions.ResourceNotFoundException;
import com.example.springbootfilestorage.repository.FileRepository;
import com.example.springbootfilestorage.repository.FolderRepository;
import com.example.springbootfilestorage.security.dao.User;
import com.example.springbootfilestorage.security.usercontext.UserContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class FolderService {

    private final FolderRepository folderRepository;
    private final FileRepository fileRepository;
    private final UserContext userContext;
    private final FolderDTOMapper folderDTOMapper;
    private final int MAX_PARENT_FOLDERS = 5;
    private final DeleteFileService deleteFileService;

    public FolderService(FolderRepository folderRepository, FileRepository fileRepository, UserContext userContext,
                         FolderDTOMapper folderDTOMapper, DeleteFileService deleteFileService) {
        this.folderRepository = folderRepository;
        this.fileRepository = fileRepository;
        this.userContext = userContext;
        this.folderDTOMapper = folderDTOMapper;
        this.deleteFileService = deleteFileService;
    }

    // -------------------------------------- public methods -------------------------------------------------

    public FolderDTO saveFolder(CreateFolderDTO createFolderDTO, UUID parentUuid) {
        Folder folder = new Folder();
        folder.setName(createFolderDTO.folderName());
        folder.setOwner(userContext.getAuthenticatedUser());
        folder.setDeleted(false);
        folder.setColor(null);
        if (parentUuid != null) {
            Folder parent = folderRepository.findByUuidAndOwner(parentUuid, folder.getOwner())
                    .orElseThrow(() -> new ResourceNotFoundException("Parent folder not found"));
            folder.setParent(parent);
            if (parent.getSubfolders().size() >= MAX_PARENT_FOLDERS)
                throw new IllegalArgumentException("Maximum number of subfolders reached");
        } else folder.setParent(null);

        folderRepository.save(folder);
        return folderDTOMapper.apply(folder);
    }

    public FolderDTO renameFolder(UUID uuid, RenameFolderDTO renameFolderDTO) {
        Folder folder = findByUuid(uuid);

        folder.setName(renameFolderDTO.newFolderName());
        folderRepository.save(folder);

        return folderDTOMapper.apply(folder);
    }

    @Transactional
    public List<FolderDTO> getAllFolders() {
        Folder f = getFolderFromUser(userContext.getAuthenticatedUser());
        if (f == null) return new ArrayList<>();
        return List.of(folderDTOMapper.apply(f));
    }

    public Folder getFolderFromUser(User user) {
        return folderRepository.findAllFolders(user).orElse(null);
    }


    public void deleteFolder(UUID uuid) {
        Folder folder = findByUuid(uuid);
        if (folder == null) throw new RuntimeException("Folder to be deleted not found");
        setDeletedRecursively(folder, true);
        folderRepository.save(folder);
    }

    public List<FolderDTO> searchFoldersByName(String searchTerm) {
        return folderRepository.searchFoldersByName(searchTerm, userContext.getAuthenticatedUser())
                .stream()
                .map(folderDTOMapper)
                .toList();
    }

    public FolderDTO findHomeDTO() {
        User currentUser = userContext.getAuthenticatedUser();
        List<Folder> folders = folderRepository.findAllFoldersWithNoParents(currentUser);
        List<UploadedFile> subfolderIds = fileRepository.findAllFilesWithNoFolder(currentUser);
        Folder homeFolder = new Folder();
        homeFolder.setOwner(currentUser);
        homeFolder.setParent(null);
        homeFolder.setSubfolders(folders);
        homeFolder.setFiles(subfolderIds);
        return folderDTOMapper.apply(homeFolder);
    }


    public Folder findByUuid(UUID uuid) {
        return folderRepository.findByUuidAndOwner(uuid, userContext.getAuthenticatedUser())
                .orElseThrow(() -> new ResourceNotFoundException("Folder not found"));
    }

    // Only finds folders that belong to the current user and are not in the trash
    public Optional<Folder> findOwnFolder(UUID uuid) {
        return folderRepository.findByUuidAndOwnerAndDeletedFalse(uuid, userContext.getAuthenticatedUser());
    }

    public FolderDTO findByDTOUuid(UUID uuid) {
        return folderDTOMapper.apply(findByUuid(uuid));
    }

    public List<FolderSummaryDTO> findAllDeletedFolders() {
        return folderRepository.findAllDeletedFolders(userContext.getAuthenticatedUser())
                .stream()
                .map(f -> new FolderSummaryDTO(f.getUuid(), f.getName(), f.getColor()))
                .toList();
    }

    public void restoreFolder(UUID uuid) {
        Folder folder = findByUuid(uuid);
        if (folder == null) throw new RuntimeException("Folder to be restored not found");
        setDeletedRecursively(folder, false);
        folderRepository.save(folder);
    }

    @Transactional
    public void deleteFolderPermanently(UUID uuid) {
        Folder folder = findByUuid(uuid);
        if (folder == null) return;
        deleteFolderPermanently(folder);
    }

    @Transactional
    public void deleteFoldersToBeDeleted(LocalDate threshold) {
        folderRepository.findAllByDeletedTrueAndDeletedAtBefore(threshold).stream()
                .filter(folder -> folder.getParent() == null || !folder.getParent().isDeleted())
                .forEach(this::deleteFolderPermanently);
    }

    public FolderDTO moveFolderToFolder(MoveFolderDto moveFolderDto) {
        Folder folder = findByUuid(moveFolderDto.folderUuid());
        Folder targetFolder = findByUuid(moveFolderDto.targetFolderUuid());
        folder.setParent(targetFolder);
        folderRepository.save(folder);
        return folderDTOMapper.apply(folder);
    }

    public void deleteAllFoldersOfUser(User user) {
        folderRepository.findAllRootFoldersIncludingDeleted(user).forEach(this::deleteFolderPermanently);
    }

    public void deleteFolderPermanently(Folder folder) {
        folder.getSubfolders().forEach(this::deleteFolderPermanently);
        folder.getFiles().forEach(deleteFileService::deleteFileOnMachine);
        Folder parent = folder.getParent();
        if (parent != null) {
            parent.getSubfolders().remove(folder);
            folderRepository.save(parent);
        } else {
            folderRepository.delete(folder);
        }
    }

    public void changeColor(UUID uuid, ChangeColorDTO changeColorDTO) {
        Folder folder = findByUuid(uuid);
        String color = changeColorDTO.color();
        folder.setColor(color == null ? null : getColor(color));
        folderRepository.save(folder);
    }

    public Color getFolderColor(UUID folderUuid) {
        Folder folder = findByUuid(folderUuid);
        return folder.getColor();
    }

    // -------------------------------------- private methods -------------------------------------------------

    private Color getColor(String color) {
        return switch (color.toLowerCase()) {
            case "red" -> Color.RED;
            case "green" -> Color.GREEN;
            case "blue" -> Color.BLUE;
            case "yellow" -> Color.YELLOW;
            case "orange" -> Color.ORANGE;
            default -> throw new IllegalStateException("Unexpected value: " + color.toLowerCase());
        };
    }

    private void setDeletedRecursively(Folder folder, boolean deleted) {
        folder.setDeleted(deleted);
        folder.setDeletedAt(deleted ? LocalDate.now() : null);
        folder.getFiles().forEach(f -> {
            f.setDeleted(deleted);
            f.setDeletedAt(deleted ? LocalDate.now() : null);
        });
        folder.getSubfolders().forEach(s -> setDeletedRecursively(s, deleted));
    }
}
