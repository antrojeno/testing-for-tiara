package com.example.whatsappflow.controller;

import com.example.whatsappflow.model.NewPasswordRequest;
import com.example.whatsappflow.model.ResetPasswordRequest;
import com.example.whatsappflow.repository.UserRepository;
import com.example.whatsappflow.service.EmailService;
import com.example.whatsappflow.entity.User;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private static final String SECRET_KEY = "change_this_to_a_strong_secret";
    private static final String HMAC_ALGO = "HmacSHA256";
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ISO_DATE_TIME;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private EmailService emailService;

    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@RequestBody ResetPasswordRequest request) {
        if (request.getEmail() == null || request.getEmail().isBlank()) {
            return ResponseEntity.badRequest().body("Email is required.");
        }

        Optional<User> userOpt = userRepository.findByEmailAndActive(request.getEmail(), 1);

        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Email not found in our records.");
        }

        LocalDateTime expiry = LocalDateTime.now().plusMinutes(5);
        String token = generateToken(request.getEmail(), expiry);

        String expiryEncoded = URLEncoder.encode(expiry.toString(), StandardCharsets.UTF_8);
        String url = "http://localhost:3000/tiara-doc-app/new-password?token=" + token +
                "&email=" + request.getEmail() +
                "&expiry=" + expiryEncoded;

        // ✅ Send to actual email
        emailService.sendResetPasswordEmail(request.getEmail(), url);

        return ResponseEntity.ok("Password reset link sent to your email.");
    }

    @PostMapping("/set-new-password")
    public ResponseEntity<?> setNewPassword(@RequestBody NewPasswordRequest request) {
        if (request.getToken() == null || request.getEmail() == null ||
                request.getExpiry() == null || request.getNewPassword() == null) {
            return ResponseEntity.badRequest().body("Missing data.");
        }

        boolean valid = validateToken(
                request.getToken(),
                request.getEmail(),
                request.getExpiry());

        if (!valid) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Invalid or expired token.");
        }

        Optional<User> userOpt = userRepository.findByEmailAndActive(request.getEmail(), 1);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found.");
        }

        User user = userOpt.get();
        user.setPassword(passwordEncoder.encode(request.getNewPassword())); // 🔐 hash
        userRepository.save(user);

        return ResponseEntity.ok("Password has been reset successfully.");
    }

    public static String generateToken(String email, LocalDateTime expiry) {
        String data = email + "|" + FORMATTER.format(expiry);
        try {
            Mac mac = Mac.getInstance(HMAC_ALGO);
            mac.init(new SecretKeySpec(SECRET_KEY.getBytes(), HMAC_ALGO));
            byte[] hmacBytes = mac.doFinal(data.getBytes());
            return Base64.getUrlEncoder().withoutPadding().encodeToString(hmacBytes);
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate token", e);
        }
    }

    public static boolean validateToken(String token, String email, String expiryTimeStr) {
        try {
            LocalDateTime expiryTime = LocalDateTime.parse(expiryTimeStr, FORMATTER);
            if (LocalDateTime.now().isAfter(expiryTime))
                return false;

            String expectedToken = generateToken(email, expiryTime);
            return expectedToken.equals(token);
        } catch (Exception e) {
            return false;
        }
    }
}
