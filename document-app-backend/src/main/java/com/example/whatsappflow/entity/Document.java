package com.example.whatsappflow.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "documents")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = "files")
public class Document {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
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

    @OneToMany(mappedBy = "document", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JsonManagedReference
    private List<DocumentFile> files = new ArrayList<>();

    // Helper methods to manage relationship
    public void addFile(DocumentFile file) {
        files.add(file);
        file.setDocument(this);
    }

    public void removeFile(DocumentFile file) {
        files.remove(file);
        file.setDocument(null);
    }
}