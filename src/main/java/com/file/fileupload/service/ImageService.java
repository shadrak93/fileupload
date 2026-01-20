package com.file.fileupload.service;

import com.file.fileupload.entity.Image;
import com.file.fileupload.exception.FileUploadException;
import com.file.fileupload.repository.ImageRepository;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class ImageService {

    private final Path uploadPath;
    private final ImageRepository repository;

    public ImageService(ImageRepository repository) {
        this.uploadPath = Paths.get("uploads/images").toAbsolutePath().normalize();
        this.repository = repository;

        try {
            Files.createDirectories(uploadPath);
        } catch (IOException e) {
            throw new FileUploadException("Could not create upload directory");
        }
    }

    public Image uploadImage(MultipartFile file) {

        validateImage(file);

        // Generate safe filename
        String extension = StringUtils.getFilenameExtension(file.getOriginalFilename());
        String fileName = UUID.randomUUID() + "." + extension;

        try {
            Path targetLocation = uploadPath.resolve(fileName);
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);

            // Save metadata to DB
            Image image = new Image();
            image.setFileName(fileName);
            image.setOriginalName(file.getOriginalFilename());
            image.setFileType(file.getContentType());
            image.setFileSize(file.getSize());
            image.setFilePath(targetLocation.toString());

            return repository.save(image);

        } catch (IOException e) {
            throw new FileUploadException("Failed to upload image");
        }
    }

    private void validateImage(MultipartFile file) {

        if (file.isEmpty()) {
            throw new FileUploadException("File is empty");
        }

        if (file.getContentType() == null || !file.getContentType().startsWith("image/")) {
            throw new FileUploadException("Only image files are allowed");
        }

        if (file.getSize() > 5 * 1024 * 1024) {
            throw new FileUploadException("File size exceeds 5MB");
        }
    }
}
