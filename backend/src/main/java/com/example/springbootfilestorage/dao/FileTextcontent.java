package com.example.springbootfilestorage.dao;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * Persistent entity that stores the textual content associated with an uploaded file.
 */
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "file_textcontents")
public class FileTextcontent extends BaseDAO {

    @Column(name = "content", columnDefinition = "LONGTEXT")
    private String content;

    public static List<Filetype> fileTypesForExtraction() {
        // List of file types for which textual content extraction is supported.
        return List.of(Filetype.PDF);
    }
}
