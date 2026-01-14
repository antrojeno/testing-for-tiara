package com.example.whatsappflow.controller;

import java.io.IOException;
import java.util.List;

import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.example.whatsappflow.entity.Document;
import com.example.whatsappflow.model.DocumentDTO;
import com.example.whatsappflow.model.DocumentDataDTO;
import com.example.whatsappflow.service.DocumentService;

@RestController
@RequestMapping("/document")
public class DocumentController {

    private final DocumentService documentService;

    public DocumentController(DocumentService documentService) {
        this.documentService = documentService;
    }

    @PostMapping("/upload")
    public ResponseEntity<?> uploadDocument(
            @RequestParam("name") String name,
            @RequestParam("description") String description,
            @RequestParam("createdBy") Integer createdBy,
            @RequestParam("clientId") Long clientId,
            @RequestParam("project") Long project,
            @RequestParam("files") List<MultipartFile> files) {
        try {
            Document savedDoc = documentService.saveDocument(name, description, createdBy, clientId, project, files);
            return ResponseEntity.ok(savedDoc);
        } catch (IllegalArgumentException e) {
            // Custom error message to frontend
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("File upload failed: " + e.getMessage());
        }
    }

    @GetMapping("/{clientId}")
    public ResponseEntity<List<DocumentDTO>> getDocumentsByClientId(@PathVariable Long clientId) {
        List<DocumentDTO> documents = documentService.getDocumentsByClientId(clientId);
        return ResponseEntity.ok(documents);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteDocument(@PathVariable Long id) {
        documentService.deleteDocument(id);
        return ResponseEntity.ok("Document with id " + id + " deleted successfully.");
    }

    @GetMapping("/document/{id}")
    public ResponseEntity<?> getDocumentById(@PathVariable Long id) {
        try {
            DocumentDataDTO doc = documentService.getDocumentById(id);
            return ResponseEntity.ok(doc);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @GetMapping("/download/{fileId}")
    public ResponseEntity<Resource> downloadFile(@PathVariable Long fileId) {
        return documentService.downloadFile(fileId);
    }

    @GetMapping("/preview/{fileId}")
    public ResponseEntity<Resource> previewFile(@PathVariable Long fileId) {
        return documentService.previewFile(fileId);
    }

   /*  @PostMapping("/update")
    public ResponseEntity<?> updateDocument(
            @RequestParam(value = "id") Long id,
            @RequestParam(value = "name", required = false) String name,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "modifiedBy") Integer modifiedBy,
            @RequestParam(value = "project", required = false) Long project,
            @RequestParam(value = "files", required = false) List<MultipartFile> newFiles,
            @RequestParam(value = "filesToDelete", required = false) List<Long> filesToDelete) {
        try {
            Document updatedDoc = documentService.updateDocument(id, name, description, modifiedBy, project, newFiles,
                    filesToDelete);
            return ResponseEntity.ok(new DocumentDataDTO(updatedDoc)); // ✅ return DTO
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("File handling error: " + e.getMessage());
        }
    } */

      @PostMapping("/update")
public ResponseEntity<?> updateDocument(
        @RequestParam(value = "id") Long id,
        @RequestParam(value = "name", required = false) String name,
        @RequestParam(value = "description", required = false) String description,
        @RequestParam(value = "modifiedBy") Integer modifiedBy,
        @RequestParam(value = "project", required = false) Long project,
        @RequestParam(value = "files", required = false) List<MultipartFile> newFiles,
        @RequestParam(value = "filesToDelete", required = false) List<Long> filesToDelete) {
    
    System.out.println("========================================");
    System.out.println("📝 UPDATE DOCUMENT CONTROLLER CALLED");
    System.out.println("Document ID: " + id);
    System.out.println("Name: " + name);
    System.out.println("Modified By: " + modifiedBy);
    System.out.println("Project: " + project);
    System.out.println("New Files: " + (newFiles != null ? newFiles.size() : 0));
    System.out.println("Files to Delete: " + (filesToDelete != null ? filesToDelete.size() : 0));
    
    try {
        Document updatedDoc = documentService.updateDocument(
            id, name, description, modifiedBy, project, newFiles, filesToDelete
        );
        
        System.out.println("✅ Document updated successfully: " + updatedDoc.getId());
        System.out.println("========================================");
        
        // Return simple success response
        return ResponseEntity.ok()
            .body(new java.util.HashMap<String, Object>() {{
                put("id", updatedDoc.getId());
                put("name", updatedDoc.getName());
                put("message", "Document updated successfully");
            }});
            
    } catch (IllegalArgumentException e) {
        System.err.println("❌ Validation error: " + e.getMessage());
        System.err.println("========================================");
        return ResponseEntity.badRequest().body(e.getMessage());
        
    } catch (RuntimeException e) {
        System.err.println("❌ Runtime error: " + e.getMessage());
        e.printStackTrace();
        System.err.println("========================================");
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        
    } catch (IOException e) {
        System.err.println("❌ File handling error: " + e.getMessage());
        e.printStackTrace();
        System.err.println("========================================");
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("File handling error: " + e.getMessage());
                
    } catch (Exception e) {
        System.err.println("❌ Unexpected error: " + e.getMessage());
        e.printStackTrace();
        System.err.println("========================================");
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Unexpected error occurred: " + e.getMessage());
    }
}

    @DeleteMapping("delete-file/{id}")
    public ResponseEntity<Void> deleteFile(@PathVariable Long id) {
        documentService.deleteFileById(id);
        return ResponseEntity.noContent().build();
    }

}
