package com.example.whatsappflow.mapper;

import com.example.whatsappflow.entity.Document;
import com.example.whatsappflow.model.DocumentDTO;

public class DocumentMapper {

    public static DocumentDTO toDTO(Document doc) {
        DocumentDTO dto = new DocumentDTO();
        dto.setId(doc.getId());
        dto.setClientId(doc.getClientId());
        dto.setName(doc.getName());
        dto.setDescription(doc.getDescription());
        dto.setProject(doc.getProject());
        dto.setCreatedBy(doc.getCreatedBy());
        dto.setCreatedDate(doc.getCreatedDate());
        dto.setModifiedBy(doc.getModifiedBy());
        dto.setModifiedDate(doc.getModifiedDate());
        dto.setActive(doc.getActive());
        return dto;
    }
}
