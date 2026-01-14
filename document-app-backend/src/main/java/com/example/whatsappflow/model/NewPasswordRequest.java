package com.example.whatsappflow.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NewPasswordRequest {
    private String email;
    private String newPassword;
    private String token;
    private String expiry;
}