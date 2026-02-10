package com.exam.online.controller;

import com.exam.online.entity.Payment;
import com.exam.online.entity.Subscription;
import com.exam.online.entity.User;
import com.exam.online.repository.PaymentRepository;
import com.exam.online.repository.SubscriptionRepository;
import com.exam.online.repository.UserRepository;
import com.exam.online.service.PaymentService;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/payment")
@CrossOrigin(origins = "*")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private SubscriptionRepository subscriptionRepository;

    @Autowired
    private UserRepository userRepository;

    @PostMapping("/create-order")
    public ResponseEntity<?> createOrder(Authentication authentication) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            String username = authentication.getName();
            User user = userRepository.findByUsername(username).orElseThrow();

            String orderId = paymentService.createOrder(user.getUserId());
            
            // Save payment record
            Payment payment = new Payment();
            payment.setUser(user);
            payment.setRazorpayOrderId(orderId);
            payment.setAmount(paymentService.getSubscriptionAmount() / 100.0);
            payment.setStatus("CREATED");
            paymentRepository.save(payment);

            response.put("success", true);
            response.put("orderId", orderId);
            response.put("amount", paymentService.getSubscriptionAmount());
            response.put("currency", "INR");
            response.put("keyId", paymentService.getRazorpayKeyId());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/verify")
    public ResponseEntity<?> verifyPayment(@RequestBody Map<String, String> paymentData, Authentication authentication) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            String orderId = paymentData.get("razorpay_order_id");
            String paymentId = paymentData.get("razorpay_payment_id");
            String signature = paymentData.get("razorpay_signature");

            boolean isValid = paymentService.verifyPaymentSignature(orderId, paymentId, signature);
            
            if (isValid) {
                String username = authentication.getName();
                User user = userRepository.findByUsername(username).orElseThrow();

                // Update payment
                Payment payment = paymentRepository.findByRazorpayOrderId(orderId).orElseThrow();
                payment.setRazorpayPaymentId(paymentId);
                payment.setRazorpaySignature(signature);
                payment.setStatus("SUCCESS");
                payment.setPaidAt(LocalDateTime.now());
                paymentRepository.save(payment);

                // Create subscription
                Subscription subscription = new Subscription();
                subscription.setUser(user);
                subscription.setAmount(payment.getAmount());
                subscription.setStartDate(LocalDateTime.now());
                subscription.setEndDate(LocalDateTime.now().plusYears(1));
                subscription.setStatus("ACTIVE");
                subscriptionRepository.save(subscription);

                response.put("success", true);
                response.put("message", "Payment verified and subscription activated");
            } else {
                response.put("success", false);
                response.put("message", "Payment verification failed");
            }
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/subscription-status")
    public ResponseEntity<?> getSubscriptionStatus(Authentication authentication) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            String username = authentication.getName();
            User user = userRepository.findByUsername(username).orElseThrow();

            Subscription subscription = subscriptionRepository.findByUserAndStatus(user, "ACTIVE").orElse(null);
            
            if (subscription != null) {
                response.put("hasSubscription", true);
                response.put("endDate", subscription.getEndDate());
                response.put("status", subscription.getStatus());
            } else {
                response.put("hasSubscription", false);
            }
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}
