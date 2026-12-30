package com.example.springbootfilestorage.scripts.schedules;

import com.example.springbootfilestorage.dao.FileTextcontent;
import com.example.springbootfilestorage.dao.Filetype;
import com.example.springbootfilestorage.repository.FileRepository;
import com.example.springbootfilestorage.service.FileTextcontentService;
import org.springframework.core.io.FileSystemResource;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Scheduled service that extracts and stores searchable text content for uploaded files
 * that do not yet have associated text content.
 *
 * Files for which text extraction fails are skipped without being updated.
 */
@Service
public class ExtractFileTextcontentJob {

    private final FileTextcontentService fileTextcontentService;
    private final FileRepository fileRepository;
    private final List<Filetype> fileTypesForExtraction = FileTextcontent.fileTypesForExtraction();

    public ExtractFileTextcontentJob(FileTextcontentService fileTextcontentService, FileRepository fileRepository) {
        this.fileTextcontentService = fileTextcontentService;
        this.fileRepository = fileRepository;
    }

    @Scheduled(cron = "0 0 5 * * ?")
    public void execute() {
        System.out.println("ExtractFileTextcontentJob executed");
        fileRepository.findAllWithoutTextcontent(fileTypesForExtraction).forEach(u -> {
            FileTextcontent textcontent = fileTextcontentService.create(new FileSystemResource(u.getStoragePath()));
            if (textcontent == null) return;
            u.setFileTextcontent(textcontent);
            fileRepository.save(u);
        });
    }
}
