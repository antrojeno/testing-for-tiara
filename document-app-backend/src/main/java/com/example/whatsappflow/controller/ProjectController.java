package com.example.whatsappflow.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.whatsappflow.entity.Project;
import com.example.whatsappflow.service.ProjectService;

@RestController
@RequestMapping("/project")
public class ProjectController {

    @Autowired
    private ProjectService projectService;

    // Create account
   // @PostMapping
  //  public Project createAccount(@RequestBody Project account) {
        //return projectService.saveAccount(account);
 //   }

      // ✅ CREATE PROJECT (project_code will be auto-generated in service)
    @PostMapping
    public Project createProject(@RequestBody Project project) {
        return projectService.saveAccount(project);
    }

    // Get all accounts
    @GetMapping("/active/{clientId}")
    public List<Project> getActiveAccountsByClient(@PathVariable Long clientId) {
        return projectService.getActiveAccountsByClient(clientId);
    }

    // Get account by id
    @GetMapping("/{id}")
    public Project getAccountById(@PathVariable Long id) {
        return projectService.getAccountById(id);
    }

    // Update account
    @PutMapping("/update")
    public Project updateAccount( @RequestBody Project account) {
        return projectService.updateAccount(account);
    }

    // Delete account
    @DeleteMapping("/{id}")
    public void deleteAccount(@PathVariable Long id) {
        projectService.deleteAccount(id);
    }
}
