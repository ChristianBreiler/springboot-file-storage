package com.example.springbootfilestorage.controller;

import com.example.springbootfilestorage.dao.Color;
import com.example.springbootfilestorage.service.FolderService;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Controller
@RequestMapping("/colors")
public class ColorController {

    private final FolderService folderService;

    public ColorController(FolderService folderService) {
        this.folderService = folderService;
    }
    public record ColorDTO(
            String value,
            String hex
    ) {
    }

    @GetMapping("")
    public ResponseEntity<List<ColorDTO>> index() {
        return ResponseEntity.ok(Arrays.stream(Color.values()).map(
                c -> new ColorDTO(c.toString(), c.toHex())).toList());
    }

    @GetMapping("/{folderUuid}")
    public ResponseEntity<ColorDTO> show(@PathVariable UUID folderUuid) {
        Color folderColor = folderService.getFolderColor(folderUuid);
        if (folderColor == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(new ColorDTO(folderColor.toString(), folderColor.toHex()));
    }
}
