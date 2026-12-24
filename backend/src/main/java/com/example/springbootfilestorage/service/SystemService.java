package com.example.springbootfilestorage.service;

import com.example.springbootfilestorage.scripts.system.StoragePathBean;
import com.example.springbootfilestorage.security.dao.User;
import org.springframework.stereotype.Service;
import org.springframework.util.FileSystemUtils;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Service responsible for managing file-system storage locations used by the application.
 * Provides operations for resolving, creating, validating, and deleting storage folders.
 * User-specific folders are derived from the configured root storage folder and the user's UUID.
 */
@Service
public class SystemService {

    private final StoragePathBean storagePathBean;

    public SystemService(StoragePathBean storagePathBean) {
        this.storagePathBean = storagePathBean;
    }

    // Returns the user's own storage folder and creates it if it does not exist yet
    public Path userFolder(User user) {
        try {
            return Files.createDirectories(resolveUserFolder(user));
        } catch (IOException e) {
            throw new UncheckedIOException("Could not create user folder", e);
        }
    }

    public void deleteUserFolder(User user) {
        try {
            FileSystemUtils.deleteRecursively(resolveUserFolder(user));
        } catch (IOException e) {
            throw new UncheckedIOException("Could not delete user folder", e);
        }
    }

    public void initializeCustomFileFolder(String customFolderPath) {
        Path customFolder = Paths.get(customFolderPath);
        if (!customFolder.toFile().exists())
            throw new IllegalArgumentException("Custom folder path does not exist: " + customFolderPath);
        else System.out.println("Custom folder exists at: " + customFolder.toAbsolutePath());
    }

    public void initializeFileFolder(String homeDir) throws IOException {
        Path storageFolder = Paths.get(homeDir, "file_storage_folder");
        if (!storageFolder.toFile().exists()) {
            Files.createDirectories(storageFolder);
            System.out.println("file_storage_folder created at: " + storageFolder.toAbsolutePath());
        } else System.out.println("file_storage_folder exists at: " + storageFolder.toAbsolutePath());
    }

    private Path resolveUserFolder(User user) {
        return storagePathBean.getStorageFolderPath().resolve(user.getUuid().toString());
    }
}
