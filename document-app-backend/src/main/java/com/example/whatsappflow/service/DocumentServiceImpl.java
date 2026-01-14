package com.example.whatsappflow.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.example.whatsappflow.entity.Document;
import com.example.whatsappflow.entity.DocumentFile;
import com.example.whatsappflow.mapper.DocumentMapper;
import com.example.whatsappflow.model.DocumentDTO;
import com.example.whatsappflow.model.DocumentDataDTO;
import com.example.whatsappflow.repository.DocumentFileRepository;
import com.example.whatsappflow.repository.DocumentRepository;

@Service
public class DocumentServiceImpl implements DocumentService {

    private final DocumentRepository documentRepository;
    private final DocumentFileRepository documentFileRepository;

    @Value("${file.upload.dir}")
    private String baseUploadDir;

    public DocumentServiceImpl(DocumentRepository documentRepository, DocumentFileRepository documentFileRepository) {
        this.documentRepository = documentRepository;
        this.documentFileRepository = documentFileRepository;
    }

    @Override
    public Document saveDocument(String name, String description, Integer createdBy, Long clientId, Long project,
            List<MultipartFile> files) throws IOException {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Document name cannot be null or empty");
        }

        if (documentRepository.existsByName(name.trim())) {
            throw new IllegalArgumentException("A document with the same name already exists");
        }

        Path folderPath = Paths.get(baseUploadDir, name.replaceAll("\\s+", "_"));
        Files.createDirectories(folderPath);

        Document doc = new Document();
        doc.setName(name.trim());
        doc.setDescription(description);
        doc.setCreatedBy(createdBy);
        doc.setClientId(clientId);
        doc.setProject(project);
        doc.setCreatedDate(LocalDateTime.now());
        doc.setActive(1);
        doc = documentRepository.save(doc);

        List<DocumentFile> documentFiles = new ArrayList<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");
        
        for (MultipartFile file : files) {
            String timestamp = LocalDateTime.now().format(formatter);
            String originalFilename = file.getOriginalFilename();
            String extension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            String uniqueId = UUID.randomUUID().toString().substring(0, 8);
            String newFilename = timestamp + "_" + uniqueId + extension;

            Path filePath = folderPath.resolve(newFilename);
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            DocumentFile df = new DocumentFile();
            df.setFileName(newFilename);
            df.setFilePath("/uploaded-documents/" + name.replaceAll("\\s+", "_") + "/" + newFilename);
            df.setFileType(file.getContentType());
            df.setDocument(doc);
            documentFiles.add(df);
        }

        documentFileRepository.saveAll(documentFiles);
        return doc;
    }

    @Override
    public List<DocumentDTO> getDocumentsByClientId(Long clientId) {
        return documentRepository.findByClientIdAndActiveOrderByIdDesc(clientId, 1)
                .stream()
                .map(DocumentMapper::toDTO)
                .toList();
    }

    @Override
    @Transactional
    public void deleteDocument(Long id) {
        Document document = documentRepository.findByIdAndActive(id, 1)
                .orElseThrow(() -> new RuntimeException("Document not found with id " + id));
        document.setActive(0);
        documentRepository.save(document);
    }

    @Override
    public DocumentDataDTO getDocumentById(Long id) {
        Document doc = documentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Document not found with id: " + id));
        return new DocumentDataDTO(doc);
    }

    @Override
    public ResponseEntity<Resource> downloadFile(Long fileId) {
        DocumentFile docFile = documentFileRepository.findById(fileId)
                .orElseThrow(() -> new RuntimeException("File not found with id: " + fileId));

        Path path = Paths.get(baseUploadDir).resolve(docFile.getFilePath().replace("/uploaded-documents/", ""));
        
        if (!Files.exists(path)) {
            throw new RuntimeException("File not found on server: " + path.toString());
        }

        try {
            Resource resource = new UrlResource(path.toUri());
            String contentType = Files.probeContentType(path);
            if (contentType == null) {
                contentType = "application/octet-stream";
            }

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=\"" + path.getFileName().toString() + "\"")
                    .body(resource);
        } catch (IOException e) {
            throw new RuntimeException("Error serving file: " + e.getMessage());
        }
    }

    @Override
    public ResponseEntity<Resource> previewFile(Long fileId) {
        DocumentFile docFile = documentFileRepository.findById(fileId)
                .orElseThrow(() -> new RuntimeException("File not found with id: " + fileId));

        Path path = Paths.get(baseUploadDir).resolve(docFile.getFilePath().replace("/uploaded-documents/", ""));
        
        if (!Files.exists(path)) {
            throw new RuntimeException("File not found on server: " + path.toString());
        }

        try {
            Resource resource = new UrlResource(path.toUri());
            String contentType = Files.probeContentType(path);
            if (contentType == null) {
                contentType = "application/octet-stream";
            }

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "inline; filename=\"" + path.getFileName().toString() + "\"")
                    .body(resource);
        } catch (IOException e) {
            throw new RuntimeException("Error serving file: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Document updateDocument(Long id, String name, String description,
            Integer modifiedBy, Long project,
            List<MultipartFile> newFiles,
            List<Long> filesToDelete) throws IOException {
        Document doc = documentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Document not found with id: " + id));

        if (name != null && !name.isBlank()) {
            doc.setName(name.trim());
        }
        if (description != null) {
            doc.setDescription(description.trim());
        }
        if (project != null) {
            doc.setProject(project);
        }
        doc.setModifiedBy(modifiedBy);
        doc.setModifiedDate(LocalDateTime.now());

        if (filesToDelete != null && !filesToDelete.isEmpty()) {
            List<DocumentFile> files = documentFileRepository.findAllById(filesToDelete);
            for (DocumentFile file : files) {
                try {
                    Path absolutePath = Paths.get(baseUploadDir).resolve(file.getFilePath().replace("/uploaded-documents/", ""));
                    Files.deleteIfExists(absolutePath);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
            documentFileRepository.deleteAll(files);
        }

        if (newFiles != null && !newFiles.isEmpty()) {
            Path folderPath = Paths.get(baseUploadDir, doc.getName().replaceAll("\\s+", "_"));
            Files.createDirectories(folderPath);

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

            for (MultipartFile file : newFiles) {
                String timestamp = LocalDateTime.now().format(formatter);
                String originalFilename = file.getOriginalFilename();
                String extension = "";
                if (originalFilename != null && originalFilename.contains(".")) {
                    extension = originalFilename.substring(originalFilename.lastIndexOf("."));
                }
                String uniqueId = UUID.randomUUID().toString().substring(0, 8);
                String newFilename = timestamp + "_" + uniqueId + extension;

                Path filePath = folderPath.resolve(newFilename);
                Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

                DocumentFile df = new DocumentFile();
                df.setFileName(newFilename);
                df.setFilePath("/uploaded-documents/" + doc.getName().replaceAll("\\s+", "_") + "/" + newFilename);
                df.setFileType(file.getContentType());
                df.setDocument(doc);
                documentFileRepository.save(df);
            }
        }

        return documentRepository.save(doc);
    }

    @Override
    public void deleteFileById(Long id) {
        DocumentFile file = documentFileRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("File not found with id: " + id));
        documentFileRepository.deleteById(id);
    }
}