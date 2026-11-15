package com.example.springbootfilestorage.dto.summary;

import com.example.springbootfilestorage.dao.Color;

import java.util.UUID;

// Used in the frontend for the clickable folders
public record FolderSummaryDTO(
        UUID uuid,
        String name,
        Color color
) {
}
