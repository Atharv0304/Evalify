package com.exam.online.controller;

import com.exam.online.dto.*;
import com.exam.online.service.StudentInvitationService;
import com.exam.online.service.ExamService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/student")
@PreAuthorize("hasRole('STUDENT')")
@CrossOrigin(origins = "*", maxAge = 3600)
public class StudentController {
    
    @Autowired
    private ExamService examService;
    
    @Autowired
    private StudentInvitationService invitationService;
    
    /**
     * Get all invitations for the logged-in student
     * Returns exams they have been invited to
     */
    @GetMapping("/invitations")
    public ResponseEntity<?> getMyInvitations() {
        String studentEmail = getStudentEmail();
        List<StudentInvitationDTO> invitations = invitationService.getStudentInvitations(studentEmail);
        
        return ResponseEntity.ok(
                ApiResponse.builder()
                        .success(true)
                        .message("Invitations retrieved successfully")
                        .data(invitations)
                        .build()
        );
    }
    
    /**
     * Get a specific invitation details
     */
    @GetMapping("/invitations/{invitationId}")
    public ResponseEntity<?> getInvitationDetails(@PathVariable Integer invitationId) {
        StudentInvitationDTO invitation = invitationService.getInvitation(invitationId);
        
        return ResponseEntity.ok(
                ApiResponse.builder()
                        .success(true)
                        .message("Invitation details retrieved successfully")
                        .data(invitation)
                        .build()
        );
    }
    
    /**
     * Accept an invitation to take an exam
     * Requires the test password
     */
    @PostMapping("/invitations/{examId}/accept")
    public ResponseEntity<?> acceptInvitation(
            @PathVariable Integer examId,
            @RequestParam String testPassword) {
        
        String studentEmail = getStudentEmail();
        
        // Verify the test password
        boolean isValidPassword = invitationService.verifyTestPassword(examId, studentEmail, testPassword);
        
        if (!isValidPassword) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.builder()
                            .success(false)
                            .message("Invalid test password")
                            .build());
        }
        
        // Accept the invitation
        StudentInvitationDTO invitation = invitationService.acceptInvitation(examId, studentEmail);
        
        return ResponseEntity.ok(
                ApiResponse.builder()
                        .success(true)
                        .message("Invitation accepted successfully")
                        .data(invitation)
                        .build()
        );
    }
    
    /**
     * Get all available exams for the student
     * Shows exams they're invited to or can access
     */
    @GetMapping("/exams")
    public ResponseEntity<?> getAvailableExams() {
        String studentEmail = getStudentEmail();
        List<StudentInvitationDTO> invitations = invitationService.getStudentInvitations(studentEmail);
        
        return ResponseEntity.ok(
                ApiResponse.builder()
                        .success(true)
                        .message("Available exams retrieved successfully")
                        .data(invitations)
                        .build()
        );
    }
    
    /**
     * Start taking an exam (after accepting invitation)
     * Returns exam details with questions
     */
    @GetMapping("/exams/{examId}/start")
    public ResponseEntity<?> startExam(@PathVariable Integer examId) {
        String studentEmail = getStudentEmail();
        
        // Verify student has accepted this invitation
        StudentInvitationDTO invitation = null;
        try {
            // Get invitation by exam and email
            List<StudentInvitationDTO> invitations = invitationService.getStudentInvitations(studentEmail);
            invitation = invitations.stream()
                    .filter(inv -> inv.getExamId().equals(examId) && "ACCEPTED".equals(inv.getStatus()))
                    .findFirst()
                    .orElse(null);
        } catch (Exception e) {
            // Student hasn't accepted invitation
        }
        
        if (invitation == null) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.builder()
                            .success(false)
                            .message("You must accept the invitation before taking this exam")
                            .build());
        }
        
        // Get exam details with questions
        ExamDTO exam = examService.getExamById(examId);
        
        return ResponseEntity.ok(
                ApiResponse.builder()
                        .success(true)
                        .message("Exam started successfully")
                        .data(exam)
                        .build()
        );
    }
    
    /**
     * Get student's exam history/results
     */
    @GetMapping("/results")
    public ResponseEntity<?> getMyResults() {
        String studentEmail = getStudentEmail();
        List<?> results = examService.getStudentResults(studentEmail);
        
        return ResponseEntity.ok(
                ApiResponse.builder()
                        .success(true)
                        .message("Results retrieved successfully")
                        .data(results)
                        .build()
        );
    }
    
    /**
     * Get specific exam result
     */
    @GetMapping("/results/{examId}")
    public ResponseEntity<?> getExamResult(@PathVariable Integer examId) {
        String studentEmail = getStudentEmail();
        Object result = examService.getStudentExamResult(studentEmail, examId);
        
        return ResponseEntity.ok(
                ApiResponse.builder()
                        .success(true)
                        .message("Exam result retrieved successfully")
                        .data(result)
                        .build()
        );
    }
    
    /**
     * Helper method to get student email from security context
     */
    private String getStudentEmail() {
        return SecurityContextHolder.getContext().getAuthentication().getPrincipal().toString();
    }
}
