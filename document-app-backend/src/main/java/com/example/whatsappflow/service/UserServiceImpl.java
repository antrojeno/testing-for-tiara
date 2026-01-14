package com.example.whatsappflow.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.whatsappflow.entity.Client;
import com.example.whatsappflow.entity.User;
import com.example.whatsappflow.entity.UserProject;
import com.example.whatsappflow.model.RegistrationRequestDTO;
import com.example.whatsappflow.model.UserDTO;
import com.example.whatsappflow.repository.ClientRepository;
import com.example.whatsappflow.repository.UserProjectRepository;
import com.example.whatsappflow.repository.UserRepository;
import com.example.whatsappflow.security.JwtUtil;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ClientRepository clientRepository;

    @Autowired
    private UserProjectRepository userProjectRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public UserDTO login(UserDTO request) {
        User user = userRepository.findByEmail(request.getEmail());
        if (user != null && passwordEncoder.matches(request.getPassword(), user.getPassword())) {

            UserDetails userDetails = loadUserByUsername(request.getEmail());
            String jwt = jwtUtil.generateToken(userDetails);

            UserDTO dto = new UserDTO();
            dto.setUserId(user.getUserId());
            dto.setClientId(user.getClientId());
            dto.setEmail(user.getEmail());
            dto.setUsername(user.getUsername());
            dto.setRole(user.getRole());
            dto.setToken(jwt);

            return dto;
        }
        throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email);
        if (user == null) {
            throw new UsernameNotFoundException("User not found");
        }
        return new org.springframework.security.core.userdetails.User(
                user.getEmail(),
                user.getPassword(),
                new ArrayList<>()
        );
    }

    @Override
    public List<UserDTO> getAllUsers(Long clientId) {
        return userRepository.findByClientIdOrderByUserIdDesc(clientId)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<UserDTO> getActiveAllUsers(Long clientId) {
        return userRepository.findByClientIdAndActiveOrderByUserIdDesc(clientId, 1)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    private UserDTO mapToDTO(User entity) {
        UserDTO dto = new UserDTO();
        dto.setUserId(entity.getUserId());
        dto.setClientId(entity.getClientId());
        dto.setFirstName(entity.getFirstName());
        dto.setLastName(entity.getLastName());
        dto.setEmail(entity.getEmail());
        dto.setUsername(entity.getUsername());
        dto.setPhone(entity.getPhone());
        dto.setRole(entity.getRole());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setModifiedAt(entity.getModifiedAt());
        dto.setProfileImage(entity.getProfileImage());
        dto.setPassword(entity.getPassword()); // ✅ Include encoded password for form

        List<Long> projectIds = userProjectRepository
                .findByUserId(entity.getUserId())
                .stream()
                .map(UserProject::getProjectId)
                .collect(Collectors.toList());

        dto.setProjectIds(projectIds);
        return dto;
    }

    @Override
    @Transactional
    public User saveUserWithProjects(UserDTO dto) {
        if (userRepository.findByEmailAndActive(dto.getEmail(), 1).isPresent()) {
            throw new RuntimeException("Email already registered.");
        }

        if (userRepository.findByPhoneAndActive(dto.getPhone(), 1).isPresent()) {
            throw new RuntimeException("Phone already registered.");
        }

        User user = new User();
        user.setFirstName(dto.getFirstName());
        user.setLastName(dto.getLastName());
        user.setEmail(dto.getEmail());
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setPhone(dto.getPhone());
        user.setClientId(dto.getClientId());
        user.setRole(dto.getRole());
        user.setCreatedBy(dto.getCreatedBy());
        user.setActive(1);
        
        User savedUser = userRepository.save(user);

        // ✅ Save user projects
        if (dto.getProjectIds() != null && !dto.getProjectIds().isEmpty()) {
            for (Long projectId : dto.getProjectIds()) {
                UserProject up = new UserProject();
                up.setUserId(savedUser.getUserId());
                up.setProjectId(projectId);
                userProjectRepository.save(up);
            }
        }

        return savedUser;
    }

    @Override
    @Transactional
    public User updateUser(UserDTO dto) {

        User user = userRepository.findByUserId(dto.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setFirstName(dto.getFirstName());
        user.setLastName(dto.getLastName());
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());
        user.setRole(dto.getRole());
        user.setModifiedBy(dto.getModifiedBy());
        user.setProfileImage(dto.getProfileImage());

        userRepository.save(user);

        // ✅ ALWAYS CLEAR OLD PROJECTS FIRST
        userProjectRepository.deleteByUserId(user.getUserId());

        // ✅ THEN INSERT NEW PROJECTS
        if (dto.getProjectIds() != null && !dto.getProjectIds().isEmpty()) {
            for (Long projectId : dto.getProjectIds()) {
                UserProject up = new UserProject();
                up.setUserId(user.getUserId());
                up.setProjectId(projectId);
                userProjectRepository.save(up);
            }
        }

        return user;
    }

    @Override
    public Optional<User> getUserById(Integer id) {
        return userRepository.findByUserId(id);
    }

    // ✅ NEW METHOD: Get UserDTO with projectIds
    @Override
    public Optional<UserDTO> getUserDTOById(Integer id) {
        return userRepository.findByUserId(id)
                .map(this::mapToDTO);
    }

    @Override
    public int deleteUser(Integer id) {
        Optional<User> opt = userRepository.findByUserId(id);
        if (opt.isPresent()) {
            User u = opt.get();
            u.setActive(0);
            userRepository.save(u);
            return 200;
        }
        return 400;
    }

    @Override
    public User registerNewUserWithClient(RegistrationRequestDTO dto) {

        if (clientRepository.findByClientPhone(dto.getClientPhone()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Client phone exists");
        }

        Client client = new Client();
        client.setClientName(dto.getClientName());
        client.setClientPhone(dto.getClientPhone());
        client.setCreatedDate(LocalDateTime.now());
        Client savedClient = clientRepository.save(client);

        User user = new User();
        user.setEmail(dto.getEmail());
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setFirstName(dto.getFirstName());
        user.setLastName(dto.getLastName());
        user.setPhone("91" + dto.getPhone());
        user.setClientId(savedClient.getClientId());
        user.setActive(1);
        user.setRole(1);

        return userRepository.save(user);
    }
}