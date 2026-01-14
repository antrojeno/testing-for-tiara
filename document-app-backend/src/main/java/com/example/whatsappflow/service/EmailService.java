package com.example.whatsappflow.service;

public interface EmailService {
    
    void sendResetPasswordEmail(String to, String resetUrl);
}