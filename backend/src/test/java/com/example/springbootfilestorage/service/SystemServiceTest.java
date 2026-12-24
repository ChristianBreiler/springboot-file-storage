package com.example.springbootfilestorage.service;

import com.example.springbootfilestorage.scripts.system.StoragePathBean;
import com.example.springbootfilestorage.security.dao.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class SystemServiceTest {

    @TempDir
    Path tempDir;

    private SystemService systemService;

    @BeforeEach
    void setUp() {
        systemService = new SystemService(new StoragePathBean(tempDir.toString()));
    }

    @Test
    void userFolder_createsFolderNamedAfterUuid() {
        User user = user();

        Path folder = systemService.userFolder(user);

        assertThat(folder).isEqualTo(tempDir.resolve(user.getUuid().toString())).isDirectory();
        // A second upload reuses the folder
        assertThat(systemService.userFolder(user)).isEqualTo(folder);
    }

    @Test
    void deleteUserFolder_removesOnlyThatUsersFiles() throws IOException {
        User user = user();
        User other = user();
        Files.writeString(systemService.userFolder(user).resolve("a.pdf"), "a");
        Path otherFile = Files.writeString(systemService.userFolder(other).resolve("b.pdf"), "b");

        systemService.deleteUserFolder(user);

        assertThat(tempDir.resolve(user.getUuid().toString())).doesNotExist();
        assertThat(otherFile).exists();
    }

    @Test
    void deleteUserFolder_missingFolder_doesNothing() {
        systemService.deleteUserFolder(user());

        assertThat(tempDir).isEmptyDirectory();
    }

    private User user() {
        User user = new User();
        user.setUuid(UUID.randomUUID());
        return user;
    }
}
