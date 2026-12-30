package com.example.springbootfilestorage.repository;

import com.example.springbootfilestorage.dao.Filetype;
import com.example.springbootfilestorage.dao.UploadedFile;
import com.example.springbootfilestorage.security.dao.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface FileRepository extends JpaRepository<UploadedFile, Long> {

    @Query("SELECT f FROM UploadedFile f WHERE f.folder IS NULL AND f.deleted = false AND f.owner = ?1")
    List<UploadedFile> findAllFilesWithNoFolder(User currentUser);

    @Query("""
                SELECT f
                FROM UploadedFile f
                WHERE LOWER(f.originalFilename) LIKE LOWER(CONCAT('%', :name, '%'))
                AND f.deleted = false
                AND f.owner = :user
            """)
    List<UploadedFile> findByName(String name, User user);

    @Query("""
                SELECT f
                FROM UploadedFile f
                JOIN f.fileTextcontent t
                WHERE LOWER(t.content) LIKE LOWER(CONCAT('%', :query, '%'))
                AND f.uuid NOT IN :excludedUuids
                AND f.deleted = false
                AND f.owner = :user
            """)
    List<UploadedFile> findByTextcontent(String query, List<UUID> excludedUuids, User user);

    @Query("""
                SELECT f
                FROM UploadedFile f
                WHERE f.filetype IN :filetypes
                AND f.fileTextcontent IS NULL
                AND f.storagePath IS NOT NULL
            """)
    List<UploadedFile> findAllWithoutTextcontent(List<Filetype> filetypes);

    @Query("SELECT CASE WHEN COUNT(f) > 0 THEN true ELSE false END FROM UploadedFile f WHERE f.storagePath = ?1 AND f.deleted = false")
    boolean physicalFileExists(String path);

    @Query("""
                SELECT f
                FROM UploadedFile f
                LEFT JOIN f.folder fo
                WHERE f.deleted = true
                AND f.owner = ?1
                AND (fo IS NULL OR fo.deleted = false)
            """)
    List<UploadedFile> findAllDeletedFiles(User authenticatedUser);

    @Query("SELECT COUNT(f) FROM UploadedFile f WHERE f.deleted = false")
    int numberOfFiles();

    @Query("SELECT f FROM UploadedFile f WHERE f.owner = ?1 ORDER BY f.size DESC LIMIT 5")
    List<UploadedFile> fiveBiggestFiles(User authenticatedUser);

    @Query("SELECT f FROM UploadedFile f WHERE f.owner = ?1 AND f.deleted = false")
    List<UploadedFile> findAllFiles(User authenticatedUser);

    @Query("SELECT f FROM UploadedFile f WHERE f.owner = ?1 AND f.deleted = false")
    Page<UploadedFile> findFilesPage(User user, Pageable pageable);

    Optional<UploadedFile> findByUuidAndOwner(UUID uuid, User owner);

    @Query("SELECT f FROM UploadedFile f WHERE  f.originalFilename LIKE %?1% AND f.folder.uuid = ?2 AND f.deleted = false")
    UploadedFile findByNameAndFolderUuid(String name, UUID folderUuid);

    List<UploadedFile> findAllByDeletedTrueAndDeletedAtBefore(LocalDate threshold);
}
