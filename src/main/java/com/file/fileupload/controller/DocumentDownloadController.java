package com.file.fileupload.controller;

import com.file.fileupload.entity.Document;
import com.file.fileupload.exception.FileUploadException;
import com.file.fileupload.repository.DocumentRepository;
import com.file.fileupload.service.DocumentDownloadService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/documents")
public class DocumentDownloadController {

    private static final Logger log = LoggerFactory.getLogger(DocumentDownloadController.class);

    private final DocumentDownloadService downloadService;
    private final DocumentRepository repository;

    public DocumentDownloadController(DocumentDownloadService downloadService,
                                      DocumentRepository repository) {
        this.downloadService = downloadService;
        this.repository = repository;
    }

   /* @GetMapping("/download/{id}")
    public ResponseEntity<Resource> downloadFile(@PathVariable Long id) {

        Document document = repository.findById(id)
                .orElseThrow(() -> new FileUploadException("File not found"));

        Resource resource = downloadService.downloadFile(id);

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(document.getDocumentType())) // ✅ FIX
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + document.getOriginalName() + "\"") // ✅ FIX
                .body(resource);
    }*/

    @GetMapping("/download/{id}")
    public ResponseEntity<Resource> downloadFile(@PathVariable Long id) {

        log.info("HTTP GET /download/{}", id);

        Document document = repository.findById(id)
                .orElseThrow(() -> {
                            log.warn("Document not found in DB for id={}", id);
                            return new RuntimeException("File not found");
                        });
        Resource resource = downloadService.downloadFile(id);
        log.info("Download successful for id={}, filename={}",id, document.getOriginalName());

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM) // ✅ FORCE DOWNLOAD
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + document.getOriginalName() + "\"")
                .contentLength(document.getDocumentSize())
                .body(resource);
    }

}
