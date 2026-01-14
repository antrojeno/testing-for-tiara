package com.example.whatsappflow.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.example.whatsappflow.entity.UserProjectAssignment;

@Repository
public interface UserProjectAssignmentRepository extends JpaRepository<UserProjectAssignment, Integer> {
    
    // Get all assigned project IDs for a user
    @Query("SELECT upa.projectId FROM UserProjectAssignment upa WHERE upa.userId = :userId AND upa.active = 1")
    List<Integer> findProjectIdsByUserId(@Param("userId") Integer userId);
    
    // Get all assignments for a user
    List<UserProjectAssignment> findByUserIdAndActive(Integer userId, Integer active);
    
    // Check if project is already assigned to user
    boolean existsByUserIdAndProjectIdAndActive(Integer userId, Integer projectId, Integer active);
    
    // Delete assignment (set active = 0)
    @Modifying
    @Transactional
    @Query("UPDATE UserProjectAssignment upa SET upa.active = 0 WHERE upa.userId = :userId AND upa.projectId = :projectId")
    void deactivateAssignment(@Param("userId") Integer userId, @Param("projectId") Integer projectId);
}