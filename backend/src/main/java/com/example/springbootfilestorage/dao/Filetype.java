package com.example.springbootfilestorage.dao;

import java.util.List;

public enum Filetype {
    PDF,
    PNG,
    MP3;

    public String toString() {
        return super.toString().toUpperCase();
    }

    public static List<Filetype> fileTypesForExtraction() { return List.of(Filetype.PDF); }

    public static List<Filetype> fileTypesForImagePreview() { return List.of(Filetype.PNG); }
}
