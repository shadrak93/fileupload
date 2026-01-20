package com.file.fileupload.service;

import com.file.fileupload.entity.Document;
import com.file.fileupload.exception.FileUploadException;
import com.file.fileupload.repository.DocumentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

@Service
public class DocumentService {

    private static final Logger log = LoggerFactory.getLogger(DocumentService.class);

    private final Path uploadPath;
    private final DocumentRepository repository;

    private static final Set<String> ALLOWED_TYPES = Set.of(
            "application/pdf",
            "application/msword",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            "text/plain"
    );

    public DocumentService(DocumentRepository repository) {
        this.uploadPath = Paths.get("uploads/documents").toAbsolutePath().normalize();
        this.repository = repository;

        try {
            Files.createDirectories(uploadPath);
        } catch (IOException e) {
            throw new FileUploadException("Could not create upload directory");
        }
    }

    public Document uploadFile(MultipartFile file) {

        validateFile(file);

        String extension = StringUtils.getFilenameExtension(file.getOriginalFilename());
        String documentName = UUID.randomUUID() + "." + extension;

        try {
            Path targetLocation = uploadPath.resolve(documentName);
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);

            Document document = new Document();

            document.setDocumentName(documentName);              // stored name
            document.setOriginalName(file.getOriginalFilename());  // original name
            document.setDocumentType(file.getContentType());       // MIME type
            document.setDocumentSize(file.getSize());              // size
            document.setDocumentPath(targetLocation.toString());   // path
            document.setUploadedAt(LocalDateTime.now());           // timestamp
            return repository.save(document);

        } catch (IOException e) {
            throw new FileUploadException("File upload failed");
        }
    }

    private void validateFile(MultipartFile file) {

        if (file.isEmpty()) {
            throw new FileUploadException("File is empty");
        }

        if (file.getContentType() == null || !ALLOWED_TYPES.contains(file.getContentType())) {
            throw new FileUploadException("Invalid file type");
        }

        if (file.getSize() > 10 * 1024 * 1024) {
            throw new FileUploadException("File size exceeds 10MB");
        }
    }
}
