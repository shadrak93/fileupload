package com.file.fileupload.service;

import com.file.fileupload.entity.Document;
import com.file.fileupload.exception.FileUploadException;
import com.file.fileupload.repository.DocumentRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;

import java.net.MalformedURLException;
import java.nio.file.Path;
import java.nio.file.Paths;

@Service
public class DocumentDownloadService {

    private static final Logger log = LoggerFactory.getLogger(DocumentDownloadService.class);

    private final DocumentRepository repository;

    public DocumentDownloadService(DocumentRepository repository) {
        this.repository = repository;
    }

    public Resource downloadFile(Long id) {
        log.info("Download request received for document id={}", id);

        // 1️⃣ Fetch document metadata from DB
        Document document = repository.findById(id)
                .orElseThrow(() -> new FileUploadException("File not found"));

        Path filePath = Paths.get(document.getDocumentPath()).normalize();
        try {
            // 2️⃣ Load file from disk

            log.info("Serving file: {}", filePath);
            Resource resource = new UrlResource(filePath.toUri());

            if (!resource.exists()) {
                log.error("File not found on disk: {}", filePath);
                throw new FileUploadException("File not found on server");
            }

            return resource;

        } catch (MalformedURLException e) {
            log.error("Failed to load file: {}", filePath, e);
            throw new FileUploadException("Invalid file path");
        }
    }
}
