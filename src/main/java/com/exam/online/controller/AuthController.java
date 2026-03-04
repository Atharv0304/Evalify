package com.exam.online.controller;

import com.exam.online.dto.ApiResponse;
import com.exam.online.dto.InternalRegisterRequest;
import com.exam.online.dto.LoginRequest;
import com.exam.online.dto.LoginResponse;
import com.exam.online.dto.RegisterRequest;
import com.exam.online.dto.TestCreatorRegistrationRequest;
import com.exam.online.service.AuthService;
import com.exam.online.service.RegistrationService;
import com.exam.online.service.TestCreatorApprovalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * AuthController - Handles authentication endpoints
 * Login and registration for users
 */
@Controller
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*", maxAge = 3600)
public class AuthController {

    @Autowired
    private AuthService authService;
    
    @Autowired
    private TestCreatorApprovalService approvalService;
    
    @Autowired
    private RegistrationService registrationService;

    /**
     * POST /api/auth/login - User login
     * @param loginRequest username and password
     * @return JWT token and user details
     */
    @PostMapping("/login")
    @ResponseBody
    public ResponseEntity<ApiResponse> login(@RequestBody LoginRequest loginRequest) {
        try {
            LoginResponse loginResponse = authService.login(loginRequest);
            return ResponseEntity.ok(ApiResponse.success("Login successful", loginResponse));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Login failed", e.getMessage()));
        }
    }



    /**
     * POST /api/auth/register-as-creator - Test Creator registration
     * New test creators can register using this endpoint
     * Status will be PENDING until admin approval
     * @param creatorRequest test creator details
     * @return success message and approval status
     */
    @PostMapping("/register")
    @ResponseBody
    public ResponseEntity<ApiResponse> register(@RequestBody RegisterRequest registerRequest) {
        try {
            System.out.println("Registration attempt for username: " + registerRequest.getUsername());
            authService.register(registerRequest);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("Registration successful. Please check your email for verification code."));
        } catch (Exception e) {
            System.err.println("Registration error: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Registration failed", e.getMessage()));
        }
    }

    @PostMapping("/register-as-creator")
    @ResponseBody
    public ResponseEntity<ApiResponse> registerAsCreator(@RequestBody TestCreatorRegistrationRequest creatorRequest) {
        try {
            // Create the user with TEST_CREATOR role
            InternalRegisterRequest registerRequest = new InternalRegisterRequest();
            registerRequest.setUsername(creatorRequest.getUsername());
            registerRequest.setEmail(creatorRequest.getEmail());
            registerRequest.setPassword(creatorRequest.getPassword());
            registerRequest.setFirstName(creatorRequest.getFirstName());
            registerRequest.setLastName(creatorRequest.getLastName());
            registerRequest.setRole("TEST_CREATOR");
            
            Integer creatorId = authService.registerAsCreator(registerRequest);
            
            // Create approval request in PENDING status
            if (creatorId != null) {
                approvalService.createApprovalRequest(creatorId);
            }
            
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success(
                            "Registration successful. Your account is pending admin approval. " +
                            "You will be able to create tests once approved.",
                            Map.of(
                                    "userId", creatorId,
                                    "status", "PENDING_APPROVAL",
                                    "message", "Please wait for admin approval to create tests"
                            )
                    ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Test creator registration failed", e.getMessage()));
        }
    }

    /**
     * POST /api/auth/verify-otp - Verify email with OTP
     * @param request containing email and otp
     * @return success message
     */
    @PostMapping("/verify-otp")
    @ResponseBody
    public ResponseEntity<ApiResponse> verifyOtp(@RequestBody Map<String, String> request) {
        try {
            String email = request.get("email");
            String otp = request.get("otp");
            authService.verifyOtp(email, otp);
            return ResponseEntity.ok(ApiResponse.success("Email verified successfully. You can now login."));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("OTP verification failed", e.getMessage()));
        }
    }

    /**
     * POST /api/auth/resend-verification - Resend OTP to email
     * @param request containing email
     * @return success message
     */
    @PostMapping("/resend-verification")
    @ResponseBody
    public ResponseEntity<ApiResponse> resendVerification(@RequestBody Map<String, String> request) {
        try {
            String email = request.get("email");
            authService.resendVerificationOtp(email);
            return ResponseEntity.ok(ApiResponse.success("New verification code sent to your email."));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Failed to resend verification", e.getMessage()));
        }
    }

    /**
     * POST /api/auth/validate - Validate JWT token
     * @param token JWT token to validate
     * @return true if valid, false otherwise
     */
    @PostMapping("/validate")
    @ResponseBody
    public ResponseEntity<ApiResponse> validateToken(@RequestParam String token) {
        Boolean isValid = authService.validateToken(token);
        return ResponseEntity.ok(ApiResponse.success("Token validation", isValid));
    }
    
    /**
     * GET /api/auth/verify - Verify email with token link
     * @param token verification token from email
     * @return redirect to login page
     */
    @GetMapping("/verify")
    public String verifyEmailByLink(@RequestParam("token") String token) {
        try {
            registrationService.verifyEmailByToken(token);
            return "redirect:/login?verified=true";
        } catch (RuntimeException e) {
            return "redirect:/login?verified=false&error=" + e.getMessage();
        }
    }
}
