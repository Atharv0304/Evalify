package com.exam.online.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Value("${app.verification.url}")
    private String verificationUrl;

    public void sendVerificationEmail(String toEmail, String otp) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(toEmail);
        message.setSubject("Email Verification OTP - Online Exam System");
        message.setText("Your OTP for email verification is: " + otp + 
                       "\n\nThis OTP is valid for 10 minutes.\n\nDo not share this OTP with anyone.");
        mailSender.send(message);
    }

    public void sendTestCreatorApprovalEmail(String toEmail, boolean approved) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(toEmail);
        message.setSubject(approved ? "Test Creator Approved" : "Test Creator Rejected");
        message.setText(approved ? 
            "Congratulations! Your Test Creator account has been approved. You can now create tests." :
            "Your Test Creator application has been rejected. Please contact admin for details.");
        mailSender.send(message);
    }

    public void sendTestInvitationEmail(String toEmail, String examName, String invitationLink) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(toEmail);
        message.setSubject("Test Invitation - " + examName);
        message.setText("You have been invited to take the test: " + examName + 
                       "\n\nClick here to start: " + invitationLink);
        mailSender.send(message);
    }

    public void sendResultNotification(String toEmail, String examName, double percentage) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(toEmail);
        message.setSubject("Test Results - " + examName);
        message.setText("Your test results for " + examName + ":\n" +
                       "Score: " + percentage + "%\n" +
                       "Login to view detailed analysis.");
        mailSender.send(message);
    }
}
