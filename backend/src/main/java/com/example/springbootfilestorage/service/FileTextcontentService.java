package com.example.springbootfilestorage.service;

import com.example.springbootfilestorage.dao.FileTextcontent;
import com.example.springbootfilestorage.repository.FileTextcontentRepository;
import org.apache.tika.Tika;
import org.apache.tika.exception.TikaException;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;

@Service
public class FileTextcontentService {

    private final FileTextcontentRepository fileTextcontentRepository;
    private final Tika tika = new Tika();

    public FileTextcontentService(FileTextcontentRepository fileTextcontentRepository) {
        this.fileTextcontentRepository = fileTextcontentRepository;
    }

    public FileTextcontent create(Resource fileResource) {
        FileTextcontent fileTextcontent = new FileTextcontent();
        try {
            String content = extractContent(fileResource);
            fileTextcontent.setContent(content);
        } catch (Exception e) {
            return null;
        }
        fileTextcontentRepository.save(fileTextcontent);
        return fileTextcontent;
    }

    private String extractContent(Resource fileResource) throws IOException, TikaException {
        try (InputStream in = fileResource.getInputStream()) {
            return tika.parseToString(in).replaceAll("\\s+", " ").trim();
        }
    }
}
