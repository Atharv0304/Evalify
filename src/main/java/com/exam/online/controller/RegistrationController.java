package com.exam.online.controller;

import com.exam.online.dto.ApiResponse;
import com.exam.online.dto.RegistrationRequest;
import com.exam.online.entity.PendingRegistration;
import com.exam.online.service.RegistrationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/registration")
@CrossOrigin(origins = "*", maxAge = 3600)
public class RegistrationController {
    
    @Autowired
    private RegistrationService registrationService;
    
    @PostMapping("/initiate")
    public ResponseEntity<ApiResponse> initiateRegistration(@RequestBody RegistrationRequest request) {
        try {
            registrationService.initiateRegistration(request);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("Verification codes sent to email and phone"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Registration failed", e.getMessage()));
        }
    }
    
    @PostMapping("/verify-email")
    public ResponseEntity<ApiResponse> verifyEmail(@RequestBody Map<String, String> request) {
        try {
            String email = request.get("email");
            String otp = request.get("otp");
            registrationService.verifyEmail(email, otp);
            
            if (registrationService.isRegistrationComplete(email)) {
                return ResponseEntity.ok(ApiResponse.success("Registration complete! You can now login"));
            } else {
                return ResponseEntity.ok(ApiResponse.success("Email verified. Please verify phone number"));
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Verification failed", e.getMessage()));
        }
    }
    
    @PostMapping("/verify-phone")
    public ResponseEntity<ApiResponse> verifyPhone(@RequestBody Map<String, String> request) {
        try {
            String email = request.get("email");
            String otp = request.get("otp");
            registrationService.verifyPhone(email, otp);
            
            if (registrationService.isRegistrationComplete(email)) {
                return ResponseEntity.ok(ApiResponse.success("Registration complete! You can now login"));
            } else {
                return ResponseEntity.ok(ApiResponse.success("Phone verified. Please verify email"));
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Verification failed", e.getMessage()));
        }
    }
    
    @GetMapping("/status/{email}")
    public ResponseEntity<ApiResponse> getStatus(@PathVariable String email) {
        try {
            PendingRegistration status = registrationService.getRegistrationStatus(email);
            return ResponseEntity.ok(ApiResponse.success("Registration status", Map.of(
                    "emailVerified", status.isEmailVerified(),
                    "phoneVerified", status.isPhoneVerified()
            )));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("Not found", e.getMessage()));
        }
    }
}
