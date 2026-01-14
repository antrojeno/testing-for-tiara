package com.example.whatsappflow.model;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

import com.example.whatsappflow.entity.Document;

@Data
@NoArgsConstructor
public class DocumentDataDTO {
    private Long id;
    private Long project;
    private String name;
    private String description;
    private Integer createdBy;
    private Long clientId;
    private LocalDateTime createdDate;
    private Integer modifiedBy;
    private LocalDateTime modifiedDate;
    private Integer active;
    private List<DocumentFileDTO> files;

    public DocumentDataDTO(Document doc) {
        this.id = doc.getId();
        this.project = doc.getProject();
        this.name = doc.getName();
        this.description = doc.getDescription();
        this.createdBy = doc.getCreatedBy();
        this.clientId = doc.getClientId();
        this.createdDate = doc.getCreatedDate();
        this.modifiedBy = doc.getModifiedBy();
        this.modifiedDate = doc.getModifiedDate();
        this.active = doc.getActive();

        this.files = doc.getFiles().stream()
                .map(f -> new DocumentFileDTO(f.getId(), f.getFilePath(), f.getFileName(), f.getFileType()))
                .toList();
    }
}