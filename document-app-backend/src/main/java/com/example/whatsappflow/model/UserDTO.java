package com.example.whatsappflow.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserDTO {
    private Integer userId;
    private String username;
    private String password;
    private String email;
    private Long clientId;
    private String firstName;
    private String lastName;
    private String phone;
    private Integer createdBy;
    private Integer modifiedBy;
    private LocalDateTime createdAt;
    private LocalDateTime modifiedAt;
    private String token;
    private Integer role;
    private String profileImage;
    private List<Long> projectIds;
}