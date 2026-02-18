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
        if (userRepository.existsByUsername(registerRequest.getUsername())) {
            throw new RuntimeException("Username already exists");
        }
        if (userRepository.existsByEmail(registerRequest.getEmail())) {
            throw new RuntimeException("Email already registered. Please use a different email or login with existing account.");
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
            String otp = String.format("%06d", (int)(Math.random() * 1000000));
            com.exam.online.entity.EmailVerificationToken token = new com.exam.online.entity.EmailVerificationToken();
            token.setUser(savedUser);
            token.setOtp(otp);
            token.setExpiryDate(java.time.LocalDateTime.now().plusMinutes(10));
            token.setUsed(false);
            tokenRepository.save(token);
            
            emailService.sendVerificationEmail(savedUser.getEmail(), otp);
            System.out.println("OTP sent to email: " + savedUser.getEmail() + " | OTP: " + otp);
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
    public void verifyOtp(String email, String otp) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        if (user.isEmailVerified()) {
            throw new RuntimeException("Email already verified");
        }
        
        com.exam.online.entity.EmailVerificationToken token = tokenRepository.findByUserAndUsed(user, false)
                .stream()
                .filter(t -> t.getOtp().equals(otp))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Invalid OTP"));
        
        if (token.isExpired()) {
            throw new RuntimeException("OTP has expired");
        }
        
        user.setEmailVerified(true);
        userRepository.save(user);
        
        token.setUsed(true);
        tokenRepository.save(token);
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
}
