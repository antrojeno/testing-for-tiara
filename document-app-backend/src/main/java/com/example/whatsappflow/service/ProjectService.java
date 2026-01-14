package com.example.whatsappflow.service;

import java.util.List;

import com.example.whatsappflow.entity.Project;

public interface ProjectService {
    
    Project saveAccount(Project project);
    
    List<Project> getActiveAccountsByClient(Long clientId);
    
    Project getAccountById(Long id);
    
    Project updateAccount(Project project);
    
    void deleteAccount(Long id);
}