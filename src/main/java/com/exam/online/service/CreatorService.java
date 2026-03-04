package com.exam.online.service;

import com.exam.online.dto.*;
import com.exam.online.entity.Creator;
import com.exam.online.repository.CreatorRepository;
import com.exam.online.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CreatorService {

    private final CreatorRepository creatorRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Value("${server.port:9999}")
    private String serverPort;

    @Transactional
    public VerificationResponse registerCreator(CreatorRegistrationRequest request) {
        // Validate input
        if (request.getName() == null || request.getName().trim().isEmpty()) {
            throw new RuntimeException("Name is required");
        }
        if (request.getEmail() == null || request.getEmail().trim().isEmpty()) {
            throw new RuntimeException("Email is required");
        }
        if (request.getPassword() == null || request.getPassword().length() < 6) {
            throw new RuntimeException("Password must be at least 6 characters");
        }

        // Check if email already exists
        if (creatorRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already registered");
        }

        // Generate verification token
        String token = UUID.randomUUID().toString();

        // Create creator
        Creator creator = Creator.builder()
                .name(request.getName())
                .email(request.getEmail().toLowerCase())
                .password(passwordEncoder.encode(request.getPassword()))
                .role("CREATOR")
                .isVerified(false)
                .verificationToken(token)
                .tokenExpiry(LocalDateTime.now().plusHours(24))
                .build();

        creatorRepository.save(creator);

        // Send verification email
        sendVerificationEmail(creator.getEmail(), token);

        return VerificationResponse.builder()
                .success(true)
                .message("Registration successful! Please check your email to verify your account.")
                .build();
    }

    @Transactional
    public VerificationResponse verifyEmail(String token) {
        System.out.println("========================================");
        System.out.println("CREATOR EMAIL VERIFICATION ATTEMPT");
        System.out.println("Token: " + token);
        
        Creator creator = creatorRepository.findByVerificationToken(token)
                .orElseThrow(() -> new RuntimeException("Invalid verification token"));

        System.out.println("Creator found: " + creator.getEmail());
        System.out.println("Token expiry: " + creator.getTokenExpiry());
        System.out.println("Current time: " + LocalDateTime.now());
        
        // Check if token expired
        if (creator.getTokenExpiry().isBefore(LocalDateTime.now())) {
            System.out.println("Token EXPIRED!");
            System.out.println("========================================");
            throw new RuntimeException("Verification token has expired");
        }

        // Mark as verified
        creator.setIsVerified(true);
        creator.setVerificationToken(null);
        creator.setTokenExpiry(null);
        creatorRepository.save(creator);
        
        System.out.println("Creator verified successfully!");
        System.out.println("========================================");

        return VerificationResponse.builder()
                .success(true)
                .message("Account verified successfully. You can now login.")
                .build();
    }

    public CreatorResponse login(CreatorLoginRequest request) {
        // Find creator by email
        Creator creator = creatorRepository.findByEmail(request.getEmail().toLowerCase())
                .orElseThrow(() -> new RuntimeException("Invalid email or password"));

        // Check password
        if (!passwordEncoder.matches(request.getPassword(), creator.getPassword())) {
            throw new RuntimeException("Invalid email or password");
        }

        // Check if email verified
        if (!creator.getIsVerified()) {
            throw new RuntimeException("Please verify your email before login.");
        }

        // Generate JWT token
        String token = jwtTokenProvider.generateToken(creator.getEmail(), "CREATOR");

        return CreatorResponse.builder()
                .id(creator.getId())
                .name(creator.getName())
                .email(creator.getEmail())
                .role(creator.getRole())
                .isVerified(creator.getIsVerified())
                .token(token)
                .build();
    }

    private void sendVerificationEmail(String toEmail, String token) {
        String verificationLink = "http://localhost:" + serverPort + "/api/creator/verify?token=" + token;

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(toEmail);
        message.setSubject("Verify Your Creator Account - Online Exam System");
        message.setText("Welcome to Online Exam System!\n\n" +
                "Please click the link below to verify your email and activate your Creator account:\n\n" +
                verificationLink + "\n\n" +
                "This link will expire in 24 hours.\n\n" +
                "If you didn't register for this account, please ignore this email.");

        mailSender.send(message);
        
        System.out.println("========================================");
        System.out.println("CREATOR VERIFICATION EMAIL SENT");
        System.out.println("Email: " + toEmail);
        System.out.println("Verification Link: " + verificationLink);
        System.out.println("Token: " + token);
        System.out.println("========================================");
    }
}
