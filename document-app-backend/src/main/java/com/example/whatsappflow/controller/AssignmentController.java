package com.example.whatsappflow.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.whatsappflow.entity.Project;
import com.example.whatsappflow.entity.UserProjectAssignment;
import com.example.whatsappflow.repository.ProjectRepository;
import com.example.whatsappflow.repository.UserProjectAssignmentRepository;

import lombok.Data;

@RestController
@RequestMapping("/assignments")
@CrossOrigin(origins = "*")
public class AssignmentController {

    @Autowired
    private UserProjectAssignmentRepository assignmentRepository;
    
    @Autowired
    private ProjectRepository projectRepository;

    // Get assigned projects for a user
    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getUserAssignedProjects(@PathVariable Integer userId) {
        try {
            // Get active assignments for this user
            List<UserProjectAssignment> assignments = 
                assignmentRepository.findByUserIdAndActive(userId, 1);
            
            System.out.println("User ID: " + userId);
            System.out.println("Assignments found: " + assignments.size());
            
            if (assignments.isEmpty()) {
                return ResponseEntity.ok(new ArrayList<>());
            }
            
            // Extract project IDs and convert Integer to Long
            List<Long> projectIds = assignments.stream()
                .map(a -> a.getProjectId().longValue())
                .collect(Collectors.toList());
            
            System.out.println("Project IDs: " + projectIds);
            
            // Get full project details
            List<Project> assignedProjects = projectRepository.findAllById(projectIds);
            
            System.out.println("Projects retrieved: " + assignedProjects.size());
            
            return ResponseEntity.ok(assignedProjects);
            
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Error: " + e.getMessage());
        }
    }
    
    // Assign projects to user (ADMIN ONLY)
    @PostMapping("/assign")
    public ResponseEntity<?> assignProjectsToUser(@RequestBody AssignmentRequest request) {
        try {
            System.out.println("Assigning projects to user: " + request.getUserId());
            System.out.println("Project IDs: " + request.getProjectIds());
            
            // Deactivate old assignments
            List<UserProjectAssignment> oldAssignments = 
                assignmentRepository.findByUserIdAndActive(request.getUserId(), 1);
            
            for (UserProjectAssignment assignment : oldAssignments) {
                assignment.setActive(0);
                assignmentRepository.save(assignment);
            }
            
            System.out.println("Deactivated " + oldAssignments.size() + " old assignments");
            
            // Create new assignments
            for (Long projectId : request.getProjectIds()) {
                UserProjectAssignment assignment = new UserProjectAssignment();
                assignment.setUserId(request.getUserId());
                assignment.setProjectId(projectId.intValue()); // Convert Long to Integer
                assignment.setAssignedBy(request.getAssignedBy());
                assignment.setActive(1);
                assignmentRepository.save(assignment);
            }
            
            System.out.println("Created " + request.getProjectIds().size() + " new assignments");
            
            return ResponseEntity.ok("Projects assigned successfully");
            
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Error: " + e.getMessage());
        }
    }
    
    // Inner class for request body with Lombok
    @Data
    public static class AssignmentRequest {
        private Integer userId;
        private List<Long> projectIds;
        private Integer assignedBy;
    }
}