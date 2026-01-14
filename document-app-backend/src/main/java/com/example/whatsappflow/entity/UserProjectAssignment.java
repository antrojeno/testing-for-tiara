package com.example.whatsappflow.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "user_project_assignments")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserProjectAssignment {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    @Column(name = "user_id", nullable = false)
    private Integer userId;
    
    @Column(name = "project_id", nullable = false)
    private Integer projectId;
    
    @Column(name = "active", nullable = false)
    private Integer active = 1; // 1 = active, 0 = inactive
    
    @Column(name = "assigned_at")
    private LocalDateTime assignedAt;
    
    @Column(name = "assigned_by")
    private Integer assignedBy;
    
    // Custom constructor for convenience
    public UserProjectAssignment(Integer userId, Integer projectId) {
        this.userId = userId;
        this.projectId = projectId;
        this.active = 1;
        this.assignedAt = LocalDateTime.now();
    }
}