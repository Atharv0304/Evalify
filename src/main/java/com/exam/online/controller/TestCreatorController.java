package com.exam.online.controller;

import com.exam.online.dto.*;
import com.exam.online.service.StudentInvitationService;
import com.exam.online.service.ExamService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/creator")
@PreAuthorize("hasRole('TEST_CREATOR')")
@CrossOrigin(origins = "*", maxAge = 3600)
public class TestCreatorController {
    
    @Autowired
    private ExamService examService;
    
    @Autowired
    private StudentInvitationService invitationService;
    
    /**
     * Create a new test/exam
     */
    @PostMapping("/exams")
    public ResponseEntity<?> createExam(@RequestBody ExamDTO examDTO) {
        String creatorUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        ExamDTO created = examService.createExamByCreator(examDTO, creatorUsername);
        return ResponseEntity.status(201).body(
                ApiResponse.builder()
                        .success(true)
                        .message("Test created successfully")
                        .data(created)
                        .build()
        );
    }
    
    /**
     * Get all tests created by the logged-in creator
     */
    @GetMapping("/exams")
    public ResponseEntity<?> getMyExams() {
        String creatorUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        List<ExamDTO> exams = examService.getExamsByCreator(creatorUsername);
        return ResponseEntity.ok(
                ApiResponse.builder()
                        .success(true)
                        .message("Tests retrieved successfully")
                        .data(exams)
                        .build()
        );
    }
    
    /**
     * Update a test
     */
    @PutMapping("/exams/{examId}")
    public ResponseEntity<?> updateExam(@PathVariable Integer examId, @RequestBody ExamDTO examDTO) {
        String creatorUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        ExamDTO updated = examService.updateExamByCreator(examId, examDTO, creatorUsername);
        return ResponseEntity.ok(
                ApiResponse.builder()
                        .success(true)
                        .message("Test updated successfully")
                        .data(updated)
                        .build()
        );
    }
    
    /**
     * Publish a test (make it visible to students)
     */
    @PutMapping("/exams/{examId}/publish")
    public ResponseEntity<?> publishExam(@PathVariable Integer examId) {
        String creatorUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        ExamDTO exam = examService.publishExamByCreator(examId, creatorUsername);
        return ResponseEntity.ok(
                ApiResponse.builder()
                        .success(true)
                        .message("Test published successfully")
                        .data(exam)
                        .build()
        );
    }
    
    /**
     * Invite students to a test via email
     */
    @PostMapping("/exams/{examId}/invite")
    public ResponseEntity<?> inviteStudent(
            @PathVariable Integer examId,
            @RequestParam String studentEmail,
            @RequestParam String testPassword) {
        
        String creatorUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        // Get creator ID from username
        Integer creatorId = getCreatorIdFromUsername(creatorUsername);
        
        StudentInvitationDTO invitation = invitationService.sendInvitation(examId, studentEmail, testPassword, creatorId);
        
        return ResponseEntity.status(201).body(
                ApiResponse.builder()
                        .success(true)
                        .message("Invitation sent to student successfully")
                        .data(invitation)
                        .build()
        );
    }
    
    /**
     * Get all invitations for a specific test
     */
    @GetMapping("/exams/{examId}/invitations")
    public ResponseEntity<?> getTestInvitations(@PathVariable Integer examId) {
        List<StudentInvitationDTO> invitations = invitationService.getExamInvitations(examId);
        return ResponseEntity.ok(
                ApiResponse.builder()
                        .success(true)
                        .message("Invitations retrieved successfully")
                        .data(invitations)
                        .build()
        );
    }
    
    /**
     * Revoke/delete an invitation
     */
    @DeleteMapping("/invitations/{invitationId}")
    public ResponseEntity<?> revokeInvitation(@PathVariable Integer invitationId) {
        invitationService.revokeInvitation(invitationId);
        return ResponseEntity.ok(
                ApiResponse.builder()
                        .success(true)
                        .message("Invitation revoked successfully")
                        .build()
        );
    }
    
    /**
     * Add/Create a question for a test
     */
    @PostMapping("/exams/{examId}/questions")
    public ResponseEntity<?> addQuestion(
            @PathVariable Integer examId,
            @RequestBody QuestionDTO questionDTO) {
        
        String creatorUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        QuestionDTO created = examService.createQuestionByCreator(examId, questionDTO, creatorUsername);
        
        return ResponseEntity.status(201).body(
                ApiResponse.builder()
                        .success(true)
                        .message("Question added successfully")
                        .data(created)
                        .build()
        );
    }
    
    /**
     * Get all questions for a test
     */
    @GetMapping("/exams/{examId}/questions")
    public ResponseEntity<?> getExamQuestions(@PathVariable Integer examId) {
        List<QuestionDTO> questions = examService.getQuestionsByExam(examId);
        return ResponseEntity.ok(
                ApiResponse.builder()
                        .success(true)
                        .message("Questions retrieved successfully")
                        .data(questions)
                        .build()
        );
    }
    
    /**
     * Helper method to get creator ID from username
     * In a production system, this would fetch from database
     */
    private Integer getCreatorIdFromUsername(String username) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        // This would be replaced with actual user lookup from service
        return 1; // Placeholder
    }
}
