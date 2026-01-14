package com.example.whatsappflow.controller;

import com.example.whatsappflow.model.DashboardStats;
import com.example.whatsappflow.entity.Document;
import com.example.whatsappflow.entity.Project;
import com.example.whatsappflow.repository.ProjectRepository;
import com.example.whatsappflow.repository.DocumentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/dashboard")
@CrossOrigin(origins = "*")
public class DashboardController {

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private DocumentRepository documentRepository;

    @GetMapping("/stats/{clientId}/{userId}")
    public ResponseEntity<?> getDashboardStats(
            @PathVariable Long clientId,
            @PathVariable Integer userId) {
        
        try {
            // Get counts using the new methods
            Integer totalProjects = projectRepository.countActiveByClientId(clientId);
            Integer totalDocuments = documentRepository.countActiveByClientId(clientId);
            Integer myProjects = projectRepository.countActiveByClientIdAndCreatedBy(clientId, userId);
            
            // Get all active projects (using your existing method)
            List<Project> allProjects = projectRepository.findByClientIdAndActiveOrderByIdDesc(clientId, 1);
            
            // Get recent documents with files (using new method, limit to 5)
            List<Document> allDocuments = documentRepository.findTop5ByClientIdWithFiles(clientId);
            List<Document> recentDocuments = allDocuments.stream()
                    .limit(5)
                    .collect(Collectors.toList());
            
            // Create response
            DashboardStats stats = new DashboardStats();
            stats.setTotalProjects(totalProjects);
            stats.setTotalDocuments(totalDocuments);
            stats.setMyProjects(myProjects);
            stats.setAllProjects(allProjects);
            stats.setRecentDocuments(recentDocuments);
            
            return ResponseEntity.ok(stats);
            
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500)
                    .body("Error loading dashboard data: " + e.getMessage());
        }
    }
}
