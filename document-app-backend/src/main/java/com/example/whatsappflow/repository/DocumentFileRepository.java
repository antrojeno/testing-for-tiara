package com.example.whatsappflow.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.whatsappflow.entity.DocumentFile;

public interface DocumentFileRepository extends JpaRepository<DocumentFile, Long> {}
