package com.file.fileupload.entity;

import jakarta.persistence.*;
import lombok.Data;


import java.time.LocalDateTime;

@Entity
@Table(name = "images")
@Data
public class Image {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String fileName;
    private String originalName;
    private String fileType;
    private Long fileSize;
    private String filePath;
    private LocalDateTime uploadedAt = LocalDateTime.now();

    // Getters and Setters
}
