package com.exam.online.service;

import com.exam.online.entity.EmailTemplate;
import com.exam.online.entity.Exam;
import com.exam.online.entity.TestInvitation;
import com.exam.online.repository.EmailTemplateRepository;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {
    
    private final JavaMailSender mailSender;
    private final EmailTemplateRepository emailTemplateRepository;
    
    @Value("${spring.mail.username:noreply@onlineexam.com}")
    private String fromEmail;
    
    @Value("${app.base-url:http://localhost:8081}")
    private String baseUrl;
    
    private static final DateTimeFormatter DATE_FORMATTER = 
        DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");
    
    @Async
    public void sendTestInvitation(TestInvitation invitation, Exam exam) {
        try {
            EmailTemplate template = emailTemplateRepository
                .findByTemplateNameAndIsActive("TEST_INVITATION", true)
                .orElseThrow(() -> new RuntimeException("Email template not found"));
            
            Map<String, String> placeholders = buildPlaceholders(invitation, exam);
            String subject = replacePlaceholders(template.getSubject(), placeholders);
            String body = replacePlaceholders(template.getBody(), placeholders);
            
            sendHtmlEmail(invitation.getCandidateEmail(), subject, body);
            
            log.info("Test invitation email sent to: {}", invitation.getCandidateEmail());
        } catch (Exception e) {
            log.error("Failed to send invitation email to: {}", 
                invitation.getCandidateEmail(), e);
            throw new RuntimeException("Failed to send email", e);
        }
    }
    
    private Map<String, String> buildPlaceholders(TestInvitation invitation, Exam exam) {
        Map<String, String> placeholders = new HashMap<>();
        placeholders.put("candidate_name", invitation.getCandidateName());
        placeholders.put("test_title", exam.getExamName());
        placeholders.put("language", exam.getSubject() != null ? exam.getSubject() : "General");
        placeholders.put("duration", String.valueOf(exam.getDurationMinutes()));
        placeholders.put("start_time", exam.getStartDate() != null ? 
            exam.getStartDate().format(DATE_FORMATTER) : "Immediately");
        placeholders.put("end_time", exam.getEndDate() != null ? 
            exam.getEndDate().format(DATE_FORMATTER) : "No deadline");
        placeholders.put("test_link", baseUrl + "/exam/access/" + invitation.getAccessToken());
        
        return placeholders;
    }
    
    private String replacePlaceholders(String template, Map<String, String> placeholders) {
        String result = template;
        for (Map.Entry<String, String> entry : placeholders.entrySet()) {
            result = result.replace("{{" + entry.getKey() + "}}", entry.getValue());
        }
        return result;
    }
    
    private void sendHtmlEmail(String to, String subject, String htmlBody) 
            throws MessagingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
        
        helper.setFrom(fromEmail);
        helper.setTo(to);
        helper.setSubject(subject);
        helper.setText(htmlBody, true);
        
        mailSender.send(message);
    }
    
    @Async
    public void sendReminderEmail(String to, String subject, String body) {
        try {
            sendHtmlEmail(to, subject, body);
            log.info("Reminder email sent to: {}", to);
        } catch (Exception e) {
            log.error("Failed to send reminder email to: {}", to, e);
        }
    }
    
    @Async
    public void sendVerificationEmail(String to, String otp) {
        try {
            String subject = "Email Verification - Online Exam System";
            String body = "<h2>Email Verification</h2><p>Your OTP is: <strong>" + otp + "</strong></p>";
            sendHtmlEmail(to, subject, body);
            log.info("Verification email sent to: {}", to);
        } catch (Exception e) {
            log.error("Failed to send verification email to: {}", to, e);
        }
    }
    
    @Async
    public void sendStudentVerificationEmail(String to, String otp) {
        sendVerificationEmail(to, otp);
    }
}
