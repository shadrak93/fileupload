package com.file.fileupload.repository;

import com.file.fileupload.entity.Image;
import org.springframework.data.jpa.repository.JpaRepository;



public interface ImageRepository extends JpaRepository<Image, Long> {
}
