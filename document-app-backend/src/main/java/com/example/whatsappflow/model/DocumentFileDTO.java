package com.example.whatsappflow.model;

import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DocumentFileDTO {
    private Long id;
    private String filePath;
    private String fileName;
    private String fileType;
}