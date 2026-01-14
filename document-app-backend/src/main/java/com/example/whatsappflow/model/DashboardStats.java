package com.example.whatsappflow.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.util.List;
import com.example.whatsappflow.entity.Project;
import com.example.whatsappflow.entity.Document;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DashboardStats {
    private Integer totalProjects;
    private Integer totalDocuments;
    private Integer myProjects;
    private List<Project> allProjects;
    private List<Document> recentDocuments;
}