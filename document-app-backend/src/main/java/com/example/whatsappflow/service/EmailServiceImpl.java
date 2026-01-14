package com.example.whatsappflow.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailServiceImpl implements EmailService {

    private static final Logger logger = LoggerFactory.getLogger(EmailServiceImpl.class);

    @Autowired
    private JavaMailSender mailSender;

    private static final String SUBJECT = "Reset Your Password - WhatsAppFlow";

    @Override
    public void sendResetPasswordEmail(String to, String resetUrl) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom("notifications@tiaraconsulting.com");
            message.setTo(to);
            message.setSubject(SUBJECT);
            message.setText(
                "Hi,\n\n" +
                "We received a request to reset your password. Click the link below to set a new password:\n\n" +
                resetUrl + "\n\n" +
                "This link will expire in 5 minutes.\n\n" +
                "If you did not request a password reset, you can safely ignore this email.\n\n" +
                "Thanks,\n" +
                "The WhatsAppFlow Team"
            );
            mailSender.send(message);
            logger.info("Password reset email sent to {}", to);
        } catch (Exception e) {
            logger.error("Failed to send password reset email to {}", to, e);
            throw new RuntimeException("Failed to send password reset email", e);
        }
    }
}