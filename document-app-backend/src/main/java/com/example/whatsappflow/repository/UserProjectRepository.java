package com.example.whatsappflow.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.example.whatsappflow.entity.UserProject;

@Repository
public interface UserProjectRepository extends JpaRepository<UserProject, Long> {

    // Fetch projects for a user
    List<UserProject> findByUserId(Integer userId);

    // 🔥 THIS IS THE FIX (delete must be transactional + modifying)
    @Transactional
    @Modifying
    @Query("DELETE FROM UserProject up WHERE up.userId = :userId")
    void deleteByUserId(@Param("userId") Integer userId);
}
