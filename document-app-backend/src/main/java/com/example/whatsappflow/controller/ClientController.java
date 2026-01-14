package com.example.whatsappflow.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.example.whatsappflow.entity.Client;
import com.example.whatsappflow.repository.ClientRepository;

import java.util.List;

@RestController
@RequestMapping("/client")

public class ClientController {

    @Autowired
    private ClientRepository repository;

    // ✅ Get all clients
    @GetMapping
    public List<Client> getAllClients() {
        return repository.findAll();
    }

    // ✅ Get client by ID
    @GetMapping("/{id}")
    public Client getClientById(@PathVariable Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Client not found with id: " + id));
    }
}
