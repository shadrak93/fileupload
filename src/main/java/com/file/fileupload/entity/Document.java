package com.file.fileupload.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "documents")
@Data
public class Document {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String documentName;
    private String originalName;
    private String documentType;
    private Long documentSize;
    private String documentPath;
    private LocalDateTime uploadedAt;
}
