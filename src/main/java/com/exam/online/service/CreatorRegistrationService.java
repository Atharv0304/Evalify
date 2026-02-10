package com.exam.online.service;

import com.exam.online.dto.CreatorRegistrationRequest;
import com.exam.online.entity.*;
import com.exam.online.repository.*;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.razorpay.Utils;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.time.LocalDateTime;
import java.util.Map;

@Service
public class CreatorRegistrationService {
    
    @Autowired
    private PendingCreatorRegistrationRepository pendingCreatorRepo;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private RoleRepository roleRepository;
    
    @Autowired
    private PaymentRepository paymentRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private EmailService emailService;
    
    @Value("${razorpay.key.id}")
    private String razorpayKeyId;
    
    @Value("${razorpay.key.secret}")
    private String razorpayKeySecret;
    
    @Transactional
    public Map<String, Object> initiateCreatorRegistration(CreatorRegistrationRequest request) {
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
        
        // Delete existing pending registration
        pendingCreatorRepo.findByEmail(request.getEmail()).ifPresent(p -> pendingCreatorRepo.delete(p));
        pendingCreatorRepo.findByUsername(request.getUsername()).ifPresent(p -> pendingCreatorRepo.delete(p));
        
        // Generate email OTP
        String emailOtp = String.format("%06d", (int)(Math.random() * 1000000));
        
        // Create pending registration
        PendingCreatorRegistration pending = PendingCreatorRegistration.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .emailOtp(emailOtp)
                .createdAt(LocalDateTime.now())
                .expiresAt(LocalDateTime.now().plusHours(24))
                .build();
        
        pendingCreatorRepo.save(pending);
        
        // Send email OTP
        emailService.sendVerificationEmail(request.getEmail(), emailOtp);
        
        return Map.of(
            "success", true,
            "message", "Verification email sent. Please verify your email to proceed with payment."
        );
    }
    
    @Transactional
    public Map<String, Object> verifyEmailAndCreatePaymentOrder(String email, String otp) {
        PendingCreatorRegistration pending = pendingCreatorRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Registration not found"));
        
        if (LocalDateTime.now().isAfter(pending.getExpiresAt())) {
            pendingCreatorRepo.delete(pending);
            throw new RuntimeException("Registration expired. Please register again");
        }
        
        if (!pending.getEmailOtp().equals(otp)) {
            throw new RuntimeException("Invalid verification code");
        }
        
        pending.setEmailVerified(true);
        pendingCreatorRepo.save(pending);
        
        // Create Razorpay order
        try {
            RazorpayClient razorpay = new RazorpayClient(razorpayKeyId, razorpayKeySecret);
            
            JSONObject orderRequest = new JSONObject();
            orderRequest.put("amount", 50000); // ₹500 in paise
            orderRequest.put("currency", "INR");
            orderRequest.put("receipt", "creator_" + email);
            
            Order order = razorpay.orders.create(orderRequest);
            
            String orderId = order.get("id");
            pending.setRazorpayOrderId(orderId);
            pendingCreatorRepo.save(pending);
            
            return Map.of(
                "success", true,
                "message", "Email verified. Please complete payment.",
                "orderId", orderId,
                "amount", 50000,
                "currency", "INR",
                "keyId", razorpayKeyId
            );
        } catch (RazorpayException e) {
            throw new RuntimeException("Payment order creation failed: " + e.getMessage());
        }
    }
    
    @Transactional
    public Map<String, Object> verifyPaymentAndCreateAccount(String razorpayOrderId, String razorpayPaymentId, 
                                                               String razorpaySignature, String email) {
        PendingCreatorRegistration pending = pendingCreatorRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Registration not found"));
        
        if (!pending.isEmailVerified()) {
            throw new RuntimeException("Email not verified");
        }
        
        // Verify payment signature
        try {
            String payload = razorpayOrderId + "|" + razorpayPaymentId;
            String generatedSignature = calculateHMAC(payload, razorpayKeySecret);
            
            if (!generatedSignature.equals(razorpaySignature)) {
                throw new RuntimeException("Invalid payment signature");
            }
        } catch (Exception e) {
            throw new RuntimeException("Payment verification failed: " + e.getMessage());
        }
        
        // Save payment record
        User tempUser = new User();
        tempUser.setEmail(email);
        
        Payment payment = new Payment();
        payment.setUser(tempUser);
        payment.setRazorpayOrderId(razorpayOrderId);
        payment.setRazorpayPaymentId(razorpayPaymentId);
        payment.setRazorpaySignature(razorpaySignature);
        payment.setAmount(500.0);
        payment.setStatus("SUCCESS");
        payment.setPaidAt(LocalDateTime.now());
        
        // Create creator account
        Role creatorRole = roleRepository.findByRoleName("TEST_CREATOR")
                .orElseThrow(() -> new RuntimeException("Creator role not found"));
        
        User user = User.builder()
                .username(pending.getUsername())
                .email(pending.getEmail())
                .password(pending.getPassword())
                .firstName(pending.getFirstName())
                .lastName(pending.getLastName())
                .role(creatorRole)
                .isActive(true)
                .emailVerified(true)
                .build();
        
        userRepository.save(user);
        
        // Update payment with actual user
        payment.setUser(user);
        paymentRepository.save(payment);
        
        // Delete pending registration
        pendingCreatorRepo.delete(pending);
        
        return Map.of(
            "success", true,
            "message", "Payment successful! Creator account created. You can now login."
        );
    }
    
    private String calculateHMAC(String data, String secret) throws Exception {
        Mac sha256_HMAC = Mac.getInstance("HmacSHA256");
        SecretKeySpec secret_key = new SecretKeySpec(secret.getBytes(), "HmacSHA256");
        sha256_HMAC.init(secret_key);
        byte[] hash = sha256_HMAC.doFinal(data.getBytes());
        StringBuilder result = new StringBuilder();
        for (byte b : hash) {
            result.append(String.format("%02x", b));
        }
        return result.toString();
    }
}
