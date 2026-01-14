package com.example.whatsappflow.service;

import java.io.IOException;
import java.util.List;

import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import com.example.whatsappflow.entity.Document;
import com.example.whatsappflow.model.DocumentDTO;
import com.example.whatsappflow.model.DocumentDataDTO;

public interface DocumentService {
    
    Document saveDocument(String name, String description, Integer createdBy, Long clientId, Long project,
            List<MultipartFile> files) throws IOException;
    
    List<DocumentDTO> getDocumentsByClientId(Long clientId);
    
    void deleteDocument(Long id);
    
    DocumentDataDTO getDocumentById(Long id);
    
    ResponseEntity<Resource> downloadFile(Long fileId);
    
    ResponseEntity<Resource> previewFile(Long fileId);
    
    Document updateDocument(Long id, String name, String description,
            Integer modifiedBy, Long project,
            List<MultipartFile> newFiles,
            List<Long> filesToDelete) throws IOException;
    
    void deleteFileById(Long id);
}