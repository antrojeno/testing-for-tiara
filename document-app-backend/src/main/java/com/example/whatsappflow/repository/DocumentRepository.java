package com.example.whatsappflow.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.whatsappflow.entity.Document;

public interface DocumentRepository extends JpaRepository<Document, Long> {
    
    // Your existing methods
    boolean existsByClientIdAndNameIgnoreCase(Long clientId, String name);
    List<Document> findByClientIdAndActiveOrderByIdDesc(Long clientId, Integer active);
    Optional<Document> findByIdAndActive(Long id, Integer active);
    boolean existsByName(String name);
    
    @EntityGraph(attributePaths = "files")
    Optional<Document> findById(Long id);
    
    // ✅ NEW: Count total active documents
    @Query("SELECT COUNT(d) FROM Document d WHERE d.clientId = :clientId AND d.active = 1")
    Integer countActiveByClientId(@Param("clientId") Long clientId);
    
    // ✅ NEW: Get recent documents with files
    @EntityGraph(attributePaths = "files")
    @Query("SELECT d FROM Document d WHERE d.clientId = :clientId AND d.active = 1 ORDER BY d.createdDate DESC")
    List<Document> findTop5ByClientIdWithFiles(@Param("clientId") Long clientId);
}