package com.example.whatsappflow.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.whatsappflow.entity.Project;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    // Existing method - find active projects by client
    List<Project> findByClientIdAndActiveOrderByIdDesc(Long clientId, Integer active);

    // 🆕 NEW - find all projects by client (for code generation)
    List<Project> findByClientIdOrderByIdDesc(Long clientId);

    // Count all active projects for a client
    @Query("SELECT COUNT(p) FROM Project p WHERE p.clientId = :clientId AND p.active = 1")
    Integer countActiveByClientId(@Param("clientId") Long clientId);

    // Count active projects created by a user
    @Query("SELECT COUNT(p) FROM Project p WHERE p.clientId = :clientId AND p.createdBy = :userId AND p.active = 1")
    Integer countActiveByClientIdAndCreatedBy(
            @Param("clientId") Long clientId,
            @Param("userId") Integer userId
    );
    
    // 🆕 NEW - Get the highest project code number for a client
    @Query("SELECT p.projectCode FROM Project p WHERE p.clientId = :clientId AND p.projectCode LIKE 'PRJ%' ORDER BY p.id DESC")
    List<String> findProjectCodesByClientId(@Param("clientId") Long clientId);
}