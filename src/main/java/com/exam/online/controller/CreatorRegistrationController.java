package com.exam.online.controller;

import com.exam.online.dto.CreatorRegistrationRequest;
import com.exam.online.dto.PaymentVerificationRequest;
import com.exam.online.service.CreatorRegistrationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/creator")
public class CreatorRegistrationController {
    
    @Autowired
    private CreatorRegistrationService creatorRegistrationService;
    
    @PostMapping("/register/initiate")
    public ResponseEntity<Map<String, Object>> initiateRegistration(@RequestBody CreatorRegistrationRequest request) {
        try {
            Map<String, Object> response = creatorRegistrationService.initiateCreatorRegistration(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }
    
    @PostMapping("/register/verify-email")
    public ResponseEntity<Map<String, Object>> verifyEmail(@RequestBody Map<String, String> request) {
        try {
            String email = request.get("email");
            String otp = request.get("otp");
            Map<String, Object> response = creatorRegistrationService.verifyEmailAndCreatePaymentOrder(email, otp);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }
    
    @PostMapping("/register/verify-payment")
    public ResponseEntity<Map<String, Object>> verifyPayment(@RequestBody PaymentVerificationRequest request) {
        try {
            Map<String, Object> response = creatorRegistrationService.verifyPaymentAndCreateAccount(
                request.getRazorpayOrderId(),
                request.getRazorpayPaymentId(),
                request.getRazorpaySignature(),
                request.getEmail()
            );
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }
}
