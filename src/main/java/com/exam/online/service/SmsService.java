package com.exam.online.service;

import org.springframework.stereotype.Service;

@Service
public class SmsService {
    
    public void sendOtp(String phoneNumber, String otp) {
        // Mock implementation - In production, integrate with Twilio, AWS SNS, or similar
        System.out.println("\n========================================");
        System.out.println("📱 PHONE VERIFICATION OTP");
        System.out.println("Phone: " + phoneNumber);
        System.out.println("OTP: " + otp);
        System.out.println("========================================\n");
        
        // Production implementation example:
        // twilioClient.messages.create(
        //     new PhoneNumber(phoneNumber),
        //     new PhoneNumber(fromNumber),
        //     "Your verification code is: " + otp
        // );
    }
}
