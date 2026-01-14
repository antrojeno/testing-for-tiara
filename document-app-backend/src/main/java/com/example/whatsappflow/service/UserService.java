package com.example.whatsappflow.service;

import java.util.List;
import java.util.Optional;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import com.example.whatsappflow.entity.User;
import com.example.whatsappflow.model.RegistrationRequestDTO;
import com.example.whatsappflow.model.UserDTO;

public interface UserService {
    
    UserDTO login(UserDTO request);
    
    UserDetails loadUserByUsername(String email) throws UsernameNotFoundException;
    
    List<UserDTO> getAllUsers(Long clientId);
    
    List<UserDTO> getActiveAllUsers(Long clientId);
    
    User saveUserWithProjects(UserDTO dto); // ✅ Changed to accept UserDTO
    
    User updateUser(UserDTO dto);
    
    Optional<User> getUserById(Integer id);
    
    Optional<UserDTO> getUserDTOById(Integer id); // ✅ NEW METHOD
    
    int deleteUser(Integer id);
    
    User registerNewUserWithClient(RegistrationRequestDTO dto);
}