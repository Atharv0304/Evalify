package com.exam.online.controller;

import com.exam.online.dto.ApiResponse;
import com.exam.online.dto.CreateExamWithQuestionsDTO;
import com.exam.online.dto.ExamDTO;
import com.exam.online.entity.User;
import com.exam.online.repository.UserRepository;
import com.exam.online.service.ExamService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * ExamController - Handles exam-related endpoints
 * CRUD operations for exams
 */
@RestController
@RequestMapping("/api/exams")
@CrossOrigin(origins = "*", maxAge = 3600)
public class ExamController {

    @Autowired
    private ExamService examService;
    
    @Autowired
    private UserRepository userRepository;

    /**
     * GET /api/exams - Get all exams
     * @return list of all exams
     */
    @GetMapping
    public ResponseEntity<ApiResponse> getAllExams() {
        try {
            List<ExamDTO> exams = examService.getAllExams();
            return ResponseEntity.ok(ApiResponse.success("Exams retrieved successfully", exams));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to retrieve exams", e.getMessage()));
        }
    }

    /**
     * GET /api/exams/published - Get published exams for students
     * @return list of published exams
     */
    @GetMapping("/published")
    public ResponseEntity<ApiResponse> getPublishedExams() {
        try {
            List<ExamDTO> exams = examService.getPublishedExams();
            return ResponseEntity.ok(ApiResponse.success("Published exams retrieved", exams));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to retrieve published exams", e.getMessage()));
        }
    }

    /**
     * GET /api/exams/{examId} - Get exam by ID
     * @param examId exam ID
     * @return exam details
     */
    @GetMapping("/{examId}")
    public ResponseEntity<ApiResponse> getExamById(@PathVariable Integer examId) {
        try {
            ExamDTO exam = examService.getExamById(examId);
            return ResponseEntity.ok(ApiResponse.success("Exam retrieved successfully", exam));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("Exam not found", e.getMessage()));
        }
    }

    /**
     * POST /api/exams - Create new exam (Admin/Creator only)
     * @param examDTO exam details
     * @return created exam
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'TEST_CREATOR')")
    public ResponseEntity<ApiResponse> createExam(@RequestBody ExamDTO examDTO) {
        try {
            ExamDTO createdExam = examService.createExam(examDTO);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("Exam created successfully", createdExam));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Failed to create exam", e.getMessage()));
        }
    }

    /**
     * PUT /api/exams/{examId} - Update exam (Admin only)
     * @param examId exam ID
     * @param examDTO updated exam details
     * @return updated exam
     */
    @PutMapping("/{examId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> updateExam(@PathVariable Integer examId, @RequestBody ExamDTO examDTO) {
        try {
            ExamDTO updatedExam = examService.updateExam(examId, examDTO);
            return ResponseEntity.ok(ApiResponse.success("Exam updated successfully", updatedExam));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Failed to update exam", e.getMessage()));
        }
    }

    /**
     * DELETE /api/exams/{examId} - Delete exam (Admin only)
     * @param examId exam ID
     * @return success message
     */
    @DeleteMapping("/{examId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> deleteExam(@PathVariable Integer examId) {
        try {
            examService.deleteExam(examId);
            return ResponseEntity.ok(ApiResponse.success("Exam deleted successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Failed to delete exam", e.getMessage()));
        }
    }

    /**
     * PUT /api/exams/{examId}/publish - Publish exam (Admin only)
     * @param examId exam ID
     * @return success message
     */
    @PutMapping("/{examId}/publish")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> publishExam(@PathVariable Integer examId) {
        try {
            examService.publishExam(examId);
            return ResponseEntity.ok(ApiResponse.success("Exam published successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Failed to publish exam", e.getMessage()));
        }
    }

    /**
     * PUT /api/exams/{examId}/unpublish - Unpublish exam (Admin only)
     * @param examId exam ID
     * @return success message
     */
    @PutMapping("/{examId}/unpublish")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> unpublishExam(@PathVariable Integer examId) {
        try {
            examService.unpublishExam(examId);
            return ResponseEntity.ok(ApiResponse.success("Exam unpublished successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Failed to unpublish exam", e.getMessage()));
        }
    }

    /**
     * GET /api/exams/search/subject - Search exams by subject
     * @param subject subject to search
     * @return list of exams matching subject
     */
    @GetMapping("/search/subject")
    public ResponseEntity<ApiResponse> searchBySubject(@RequestParam String subject) {
        try {
            List<ExamDTO> exams = examService.searchExamsBySubject(subject);
            return ResponseEntity.ok(ApiResponse.success("Search results", exams));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Search failed", e.getMessage()));
        }
    }
    
    /**
     * POST /api/exams/from-bank - Create exam from question bank
     * @param dto exam creation details with selected questions
     * @return created exam
     */
    @PostMapping("/from-bank")
    @PreAuthorize("hasRole('TEST_CREATOR')")
    public ResponseEntity<ApiResponse> createExamFromBank(@RequestBody CreateExamWithQuestionsDTO dto, Authentication auth) {
        try {
            String username = auth.getName();
            User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
            ExamDTO createdExam = examService.createExamFromQuestionBank(dto, user.getUserId());
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("Exam created from question bank", createdExam));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Failed to create exam", e.getMessage()));
        }
    }
}
