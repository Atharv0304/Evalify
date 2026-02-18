package com.exam.online.service;

import com.exam.online.dto.RegistrationRequest;
import com.exam.online.entity.PendingRegistration;
import com.exam.online.entity.Role;
import com.exam.online.entity.User;
import com.exam.online.repository.PendingRegistrationRepository;
import com.exam.online.repository.RoleRepository;
import com.exam.online.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class RegistrationService {
    
    @Autowired
    private PendingRegistrationRepository pendingRepo;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private RoleRepository roleRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private EmailService emailService;
    
    @Autowired
    private SmsService smsService;
    
    @Transactional
    public void initiateRegistration(RegistrationRequest request) {
        // Validate password match
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new RuntimeException("Passwords do not match");
        }
        
        // Check if user already exists
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Username already exists");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already registered");
        }
        
        // Check if pending registration exists
        pendingRepo.findByEmail(request.getEmail()).ifPresent(p -> pendingRepo.delete(p));
        pendingRepo.findByUsername(request.getUsername()).ifPresent(p -> pendingRepo.delete(p));
        
        // Create pending registration
        PendingRegistration pending = new PendingRegistration();
        pending.setUsername(request.getUsername());
        pending.setEmail(request.getEmail());
        pending.setPassword(passwordEncoder.encode(request.getPassword()));
        pending.setFirstName(request.getFirstName());
        pending.setLastName(request.getLastName());
        
        // Generate verification token (UUID)
        String verificationToken = java.util.UUID.randomUUID().toString();
        
        pending.setEmailOtp(verificationToken);
        pending.setPhoneVerified(true); // Skip phone verification
        pending.setCreatedAt(LocalDateTime.now());
        pending.setExpiresAt(LocalDateTime.now().plusMinutes(1));
        
        pendingRepo.save(pending);
        
        // Send verification email with link
        String verificationLink = "http://localhost:8081/api/auth/verify?token=" + verificationToken;
        emailService.sendStudentVerificationEmail(request.getEmail(), verificationLink);
    }
    
    @Transactional
    public void verifyEmailByToken(String token) {
        PendingRegistration pending = pendingRepo.findByEmailOtp(token)
                .orElseThrow(() -> new RuntimeException("Invalid verification token"));
        
        if (LocalDateTime.now().isAfter(pending.getExpiresAt())) {
            pendingRepo.delete(pending);
            throw new RuntimeException("Verification link expired. Please register again");
        }
        
        pending.setEmailVerified(true);
        pendingRepo.save(pending);
        
        // Check if both verifications complete
        checkAndCreateUser(pending);
    }
    
    @Transactional
    public void verifyEmail(String email, String otp) {
        PendingRegistration pending = pendingRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Registration not found"));
        
        if (LocalDateTime.now().isAfter(pending.getExpiresAt())) {
            pendingRepo.delete(pending);
            throw new RuntimeException("Verification expired. Please register again");
        }
        
        if (!pending.getEmailOtp().equals(otp)) {
            throw new RuntimeException("Invalid email verification code");
        }
        
        pending.setEmailVerified(true);
        pendingRepo.save(pending);
        
        // Check if both verifications complete
        checkAndCreateUser(pending);
    }
    
    @Transactional
    public void verifyPhone(String email, String otp) {
        PendingRegistration pending = pendingRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Registration not found"));
        
        if (LocalDateTime.now().isAfter(pending.getExpiresAt())) {
            pendingRepo.delete(pending);
            throw new RuntimeException("Verification expired. Please register again");
        }
        
        if (!pending.getPhoneOtp().equals(otp)) {
            throw new RuntimeException("Invalid phone verification code");
        }
        
        pending.setPhoneVerified(true);
        pendingRepo.save(pending);
        
        // Check if both verifications complete
        checkAndCreateUser(pending);
    }
    
    private void checkAndCreateUser(PendingRegistration pending) {
        if (pending.isEmailVerified() && pending.isPhoneVerified()) {
            // Create actual user account
            Role studentRole = roleRepository.findByRoleName("STUDENT")
                    .orElseThrow(() -> new RuntimeException("Student role not found"));
            
            User user = User.builder()
                    .username(pending.getUsername())
                    .email(pending.getEmail())
                    .password(pending.getPassword())
                    .firstName(pending.getFirstName())
                    .lastName(pending.getLastName())
                    .role(studentRole)
                    .isActive(true)
                    .emailVerified(true)
                    .build();
            
            userRepository.save(user);
            pendingRepo.delete(pending);
        }
    }
    
    public boolean isRegistrationComplete(String email) {
        return !pendingRepo.existsByEmail(email);
    }
    
    public PendingRegistration getRegistrationStatus(String email) {
        return pendingRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Registration not found"));
    }
}
