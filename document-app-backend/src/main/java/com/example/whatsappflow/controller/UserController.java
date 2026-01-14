package com.example.whatsappflow.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import com.example.whatsappflow.entity.User;
import com.example.whatsappflow.model.RegistrationRequestDTO;
import com.example.whatsappflow.model.UserDTO;
import com.example.whatsappflow.repository.UserRepository;
import com.example.whatsappflow.service.UserService;

@RestController
@RequestMapping("/users")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegistrationRequestDTO dto) {
        try {
            User registeredUser = userService.registerNewUserWithClient(dto);
            return ResponseEntity.ok("User registered successfully with ID: " + registeredUser.getUserId());
        } catch (ResponseStatusException e) {
            return ResponseEntity.status(e.getStatusCode()).body(e.getReason());
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody UserDTO request) {
        try {
            UserDTO dto = userService.login(request);
            return ResponseEntity.ok(dto);
        } catch (ResponseStatusException ex) {
            Map<String, String> error = new HashMap<>();
            error.put("message", ex.getReason());
            return ResponseEntity.status(ex.getStatusCode()).body(error);
        }
    }

    @GetMapping("/{clientId}")
    public ResponseEntity<List<UserDTO>> getUsers(@PathVariable Long clientId) {
        return ResponseEntity.ok(userService.getAllUsers(clientId));
    }

    @GetMapping("/active/{clientId}")
    public ResponseEntity<List<UserDTO>> getActiveAllUsers(@PathVariable Long clientId) {
        return ResponseEntity.ok(userService.getActiveAllUsers(clientId));
    }

    @PostMapping
    public ResponseEntity<?> saveUser(@RequestBody UserDTO dto) {
        try {
            User savedUser = userService.saveUserWithProjects(dto);
            return ResponseEntity.ok(savedUser);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    // ✅ ONLY ONE UPDATE ENDPOINT (DTO BASED)
    @PutMapping("/update")
    public ResponseEntity<?> updateUser(@RequestBody UserDTO dto) {
        try {
            User updated = userService.updateUser(dto);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@RequestBody UserDTO userDTO) {
        Optional<User> userOpt = userRepository.findByEmailAndActive(userDTO.getEmail(), 1);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found.");
        }

        User user = userOpt.get();
        user.setPassword(passwordEncoder.encode(userDTO.getPassword()));
        userRepository.save(user);

        return ResponseEntity.ok("Password has been reset successfully.");
    }

    // ✅ FIXED: Now returns UserDTO with projectIds
    @GetMapping("/get_user/{id}")
    public ResponseEntity<UserDTO> getUserById(@PathVariable Integer id) {
        return userService.getUserDTOById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable Integer id) {
        int num = userService.deleteUser(id);
        return ResponseEntity.ok(num);
    }
}