package com.exam.online.controller;

import com.exam.online.entity.EmailVerificationToken;
import com.exam.online.entity.User;
import com.exam.online.repository.EmailVerificationTokenRepository;
import com.exam.online.repository.UserRepository;
import com.exam.online.service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/email")
@CrossOrigin(origins = "*")
public class EmailVerificationController {

    @Autowired
    private EmailVerificationTokenRepository tokenRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmailService emailService;

    @PostMapping("/send-verification")
    public ResponseEntity<?> sendVerificationEmail(@RequestParam String email) {
        Map<String, Object> response = new HashMap<>();
        
        User user = userRepository.findByEmail(email).orElse(null);
        if (user == null) {
            response.put("success", false);
            response.put("message", "User not found");
            return ResponseEntity.badRequest().body(response);
        }

        if (user.isEmailVerified()) {
            response.put("success", false);
            response.put("message", "Email already verified");
            return ResponseEntity.badRequest().body(response);
        }

        // Delete old tokens
        tokenRepository.findByUser(user).ifPresent(tokenRepository::delete);

        // Generate 6-digit OTP
        String otp = String.format("%06d", new java.util.Random().nextInt(999999));
        EmailVerificationToken verificationToken = new EmailVerificationToken(
            otp, user, LocalDateTime.now().plusMinutes(10)
        );
        tokenRepository.save(verificationToken);

        // Send email
        emailService.sendVerificationEmail(user.getEmail(), otp);

        response.put("success", true);
        response.put("message", "Verification OTP sent to your email");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/verify")
    public ResponseEntity<?> verifyEmail(@RequestParam String otp) {
        Map<String, Object> response = new HashMap<>();

        EmailVerificationToken verificationToken = tokenRepository.findByOtp(otp).orElse(null);
        
        if (verificationToken == null) {
            response.put("success", false);
            response.put("message", "Invalid OTP");
            return ResponseEntity.badRequest().body(response);
        }

        if (verificationToken.isUsed()) {
            response.put("success", false);
            response.put("message", "OTP already used");
            return ResponseEntity.badRequest().body(response);
        }

        if (verificationToken.isExpired()) {
            response.put("success", false);
            response.put("message", "OTP expired");
            return ResponseEntity.badRequest().body(response);
        }

        // Mark email as verified
        User user = verificationToken.getUser();
        user.setEmailVerified(true);
        userRepository.save(user);

        verificationToken.setUsed(true);
        tokenRepository.save(verificationToken);

        response.put("success", true);
        response.put("message", "Email verified successfully");
        return ResponseEntity.ok(response);
    }
}
