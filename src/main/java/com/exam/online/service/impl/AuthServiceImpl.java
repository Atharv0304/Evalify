package com.exam.online.service.impl;

import com.exam.online.dto.InternalRegisterRequest;
import com.exam.online.dto.LoginRequest;
import com.exam.online.dto.LoginResponse;
import com.exam.online.dto.RegisterRequest;
import com.exam.online.dto.UserDTO;
import com.exam.online.entity.Role;
import com.exam.online.entity.User;
import com.exam.online.repository.RoleRepository;
import com.exam.online.repository.UserRepository;
import com.exam.online.security.JwtTokenProvider;
import com.exam.online.service.AuthService;
import com.exam.online.service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * AuthServiceImpl - Implementation of AuthService
 * Handles user authentication and registration
 */
@Service
public class AuthServiceImpl implements AuthService {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @Autowired(required = false)
    private EmailService emailService;

    @Autowired(required = false)
    private com.exam.online.repository.EmailVerificationTokenRepository tokenRepository;

    @Override
    public LoginResponse login(LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getUsername(),
                        loginRequest.getPassword()
                )
        );

        User user = userRepository.findByUsernameOrEmail(loginRequest.getUsername(), loginRequest.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!user.isEmailVerified()) {
            throw new RuntimeException("Please verify your email before logging in");
        }

        String token = jwtTokenProvider.generateToken(user);

        return LoginResponse.builder()
                .token(token)
                .type("Bearer")
                .userId(user.getUserId())
                .username(user.getUsername())
                .email(user.getEmail())
                .roleId(String.valueOf(user.getRole().getRoleId()))
                .message("Login successful")
                .build();
    }

    @Override
    @Transactional
    public void register(RegisterRequest registerRequest) {
        // Check username
        if (userRepository.existsByUsername(registerRequest.getUsername())) {
            throw new RuntimeException("Username already exists");
        }
        
        // Check email - DO NOT allow duplicate registration even if unverified
        if (userRepository.existsByEmail(registerRequest.getEmail())) {
            throw new RuntimeException("Email already registered. Please verify your email or use a different email address.");
        }

        String roleName = (registerRequest.getRole() != null && !registerRequest.getRole().isEmpty()) 
                ? registerRequest.getRole() : "STUDENT";
                
        Role userRole = roleRepository.findByRoleName(roleName)
                .orElseThrow(() -> new RuntimeException(roleName + " role not found"));

        User user = User.builder()
                .username(registerRequest.getUsername())
                .email(registerRequest.getEmail())
                .password(passwordEncoder.encode(registerRequest.getPassword()))
                .firstName(registerRequest.getFirstName())
                .lastName(registerRequest.getLastName())
                .role(userRole)
                .isActive(true)
                .emailVerified(false)
                .build();

        User savedUser = userRepository.save(user);
        
        try {
            // Generate 6-digit OTP
            String otp = String.format("%06d", new java.util.Random().nextInt(999999));
            
            com.exam.online.entity.EmailVerificationToken token = new com.exam.online.entity.EmailVerificationToken();
            token.setUser(savedUser);
            token.setOtp(otp);
            token.setExpiryDate(java.time.LocalDateTime.now().plusMinutes(10));
            token.setUsed(false);
            tokenRepository.save(token);
            
            emailService.sendVerificationEmail(savedUser.getEmail(), otp);
            System.out.println("========================================");
            System.out.println("OTP GENERATED FOR: " + savedUser.getEmail());
            System.out.println("OTP CODE: " + otp);
            System.out.println("EXPIRES AT: " + token.getExpiryDate());
            System.out.println("========================================");
        } catch (Exception e) {
            System.err.println("Failed to send verification email: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public Integer registerAsCreator(InternalRegisterRequest registerRequest) {
        // Check if user already exists
        if (userRepository.existsByUsername(registerRequest.getUsername())) {
            throw new RuntimeException("Username already exists");
        }
        if (userRepository.existsByEmail(registerRequest.getEmail())) {
            throw new RuntimeException("This email is already registered as Student or Creator. Please use a different email address.");
        }

        // Get TEST_CREATOR role
        Role creatorRole = roleRepository.findByRoleName("TEST_CREATOR")
                .orElseThrow(() -> new RuntimeException("Test Creator role not found"));

        // Create new test creator user
        User user = User.builder()
                .username(registerRequest.getUsername())
                .email(registerRequest.getEmail())
                .password(passwordEncoder.encode(registerRequest.getPassword()))
                .firstName(registerRequest.getFirstName())
                .lastName(registerRequest.getLastName())
                .role(creatorRole)
                .isActive(true)
                .build();

        User savedUser = userRepository.save(user);
        return savedUser.getUserId();
    }

    @Override
    @Transactional
    public void verifyOtp(String email, String otp) {
        System.out.println("========================================");
        System.out.println("VERIFYING OTP FOR: " + email);
        System.out.println("RECEIVED OTP: [" + otp + "]");
        
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found with email: " + email));
        
        if (user.isEmailVerified()) {
            throw new RuntimeException("Email already verified");
        }
        
        // Get all unused tokens for this user
        java.util.List<com.exam.online.entity.EmailVerificationToken> tokens = 
            tokenRepository.findByUserAndUsed(user, false);
        
        System.out.println("Found " + tokens.size() + " unused tokens");
        
        if (tokens.isEmpty()) {
            throw new RuntimeException("No verification token found. Please request a new OTP.");
        }
        
        // Find matching token
        com.exam.online.entity.EmailVerificationToken matchedToken = null;
        for (com.exam.online.entity.EmailVerificationToken t : tokens) {
            String storedOtp = t.getOtp();
            System.out.println("Comparing with stored OTP: [" + storedOtp + "]");
            System.out.println("Expiry: " + t.getExpiryDate() + ", Expired: " + t.isExpired());
            
            if (storedOtp != null && storedOtp.trim().equals(otp.trim())) {
                matchedToken = t;
                System.out.println("OTP MATCHED!");
                break;
            }
        }
        
        if (matchedToken == null) {
            System.out.println("OTP NOT MATCHED!");
            System.out.println("========================================");
            throw new RuntimeException("Invalid OTP. Please check and try again.");
        }
        
        if (matchedToken.isExpired()) {
            System.out.println("OTP EXPIRED!");
            System.out.println("========================================");
            throw new RuntimeException("OTP has expired. Please request a new one.");
        }
        
        // Mark as verified
        user.setEmailVerified(true);
        userRepository.save(user);
        
        matchedToken.setUsed(true);
        tokenRepository.save(matchedToken);
        
        System.out.println("EMAIL VERIFIED SUCCESSFULLY!");
        System.out.println("========================================");
    }

    @Override
    public UserDTO getCurrentUser() {
        // This will be implemented with Spring Security context
        return null;
    }

    @Override
    public void logout() {
        // Token based authentication, logout is handled on client side
    }

    @Override
    public Boolean validateToken(String token) {
        return jwtTokenProvider.validateToken(token);
    }

    @Override
    @Transactional
    public void resendVerificationOtp(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        if (user.isEmailVerified()) {
            throw new RuntimeException("Email already verified");
        }
        
        // Delete old tokens
        tokenRepository.findByUser(user).ifPresent(tokenRepository::delete);
        
        // Generate new OTP
        String otp = String.format("%06d", new java.util.Random().nextInt(999999));
        com.exam.online.entity.EmailVerificationToken token = new com.exam.online.entity.EmailVerificationToken();
        token.setUser(user);
        token.setOtp(otp);
        token.setExpiryDate(java.time.LocalDateTime.now().plusMinutes(10));
        token.setUsed(false);
        tokenRepository.save(token);
        
        // Send email
        emailService.sendVerificationEmail(user.getEmail(), otp);
        System.out.println("========================================");
        System.out.println("NEW OTP GENERATED FOR: " + user.getEmail());
        System.out.println("OTP CODE: " + otp);
        System.out.println("EXPIRES AT: " + token.getExpiryDate());
        System.out.println("========================================");
    }
}
