package com.example.whatsappflow.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.whatsappflow.entity.Project;
import com.example.whatsappflow.repository.ProjectRepository;

@Service
public class ProjectServiceImpl implements ProjectService {

    @Autowired
    private ProjectRepository projectRepository;

    @Override
    public Project saveAccount(Project project) {
        project.setActive(1);
        project.setCreatedDate(LocalDateTime.now());

        // 🔒 Generate project_code only for new projects
        if (project.getProjectCode() == null || project.getProjectCode().isEmpty()) {
            project.setProjectCode(generateProjectCode(project.getClientId()));
        }
        
        return projectRepository.save(project);
    }

    @Override
    public List<Project> getActiveAccountsByClient(Long clientId) {
        return projectRepository.findByClientIdAndActiveOrderByIdDesc(clientId, 1);
    }

    @Override
    public Project getAccountById(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account not found with id " + id));
    }

    @Override
    public Project updateAccount(Project project) {
        project.setModifiedDate(LocalDateTime.now());
        // Don't regenerate project code on update
        return projectRepository.save(project);
    }

    @Override
    public void deleteAccount(Long id) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account not found with id " + id));

        project.setActive(0); // mark as inactive
        projectRepository.save(project);
    }

    /**
     * 🔒 Sequential Project Code Generator
     * Generates codes like PRJ001, PRJ002, PRJ003, etc.
     * Per client to ensure uniqueness within each client's projects
     * 
     * @param clientId The client ID for which to generate the code
     * @return Sequential project code (e.g., PRJ027)
     */
    private String generateProjectCode(Long clientId) {
        // Get all project codes for this client
        List<String> existingCodes = projectRepository.findProjectCodesByClientId(clientId);
        
        int maxNumber = 0;
        
        // Find the highest project number
        for (String code : existingCodes) {
            if (code != null && code.startsWith("PRJ")) {
                try {
                    // Extract number from codes like "PRJ026" or "PRJ-1768212723829"
                    String numberPart = code.substring(3).replaceAll("[^0-9]", "");
                    
                    if (!numberPart.isEmpty()) {
                        int num = Integer.parseInt(numberPart);
                        // Only consider reasonable project numbers (< 10000)
                        // This filters out timestamp-based codes like PRJ-1768212723829
                        if (num < 10000 && num > maxNumber) {
                            maxNumber = num;
                        }
                    }
                } catch (NumberFormatException e) {
                    // Skip malformed codes
                    System.err.println("Skipping malformed project code: " + code);
                }
            }
        }
        
        // Generate next sequential code with 3-digit padding
        int nextNumber = maxNumber + 1;
        String newCode = String.format("PRJ%03d", nextNumber);
        
        System.out.println("Generated new project code: " + newCode + " for client: " + clientId);
        
        return newCode;
    }
}