package com.example.springbootfilestorage.controller;

import com.example.springbootfilestorage.dao.Color;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.Arrays;
import java.util.List;

@Controller
@RequestMapping("/colors")
public class ColorController {

    public record ColorDTO(
            String value,
            String hex
    ) {
    }

    @GetMapping("")
    public List<ColorDTO> index() {
        return Arrays.stream(Color.values()).map(
                c -> new ColorDTO(c.toString(), c.toHex())).toList();
    }
}
