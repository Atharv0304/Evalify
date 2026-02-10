package com.exam.online.controller;

import com.exam.online.dto.ApiResponse;
import com.exam.online.dto.ResultDTO;
import com.exam.online.service.ResultService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * ResultController - Handles exam result endpoints
 * Manages result submission, retrieval, and analytics
 */
@RestController
@RequestMapping("/api/results")
@CrossOrigin(origins = "*", maxAge = 3600)
public class ResultController {

    @Autowired
    private ResultService resultService;

    /**
     * POST /api/results/exam/{examId}/submit - Submit exam and calculate results
     * @param examId exam ID
     * @return calculated result
     */
    @PostMapping("/exam/{examId}/submit")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<ApiResponse> submitExam(@PathVariable Integer examId) {
        try {
            // Get current user from security context
            // For now, you'll need to pass studentId as parameter or extract from JWT
            Integer studentId = 1; // This should come from authentication context
            
            ResultDTO result = resultService.submitExam(examId, studentId);
            return ResponseEntity.ok(ApiResponse.success("Exam submitted successfully", result));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Failed to submit exam", e.getMessage()));
        }
    }

    /**
     * GET /api/results/exam/{examId}/student/{studentId} - Get result for specific student and exam
     * @param examId exam ID
     * @param studentId student ID
     * @return result details
     */
    @GetMapping("/exam/{examId}/student/{studentId}")
    @PreAuthorize("hasAnyRole('STUDENT', 'ADMIN')")
    public ResponseEntity<ApiResponse> getResultByExamAndStudent(
            @PathVariable Integer examId,
            @PathVariable Integer studentId) {
        try {
            ResultDTO result = resultService.getResultByExamAndStudent(examId, studentId);
            return ResponseEntity.ok(ApiResponse.success("Result retrieved successfully", result));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("Result not found", e.getMessage()));
        }
    }

    /**
     * GET /api/results/student/{studentId} - Get all results for a student
     * @param studentId student ID
     * @return list of student's results
     */
    @GetMapping("/student/{studentId}")
    @PreAuthorize("hasAnyRole('STUDENT', 'ADMIN')")
    public ResponseEntity<ApiResponse> getResultsByStudent(@PathVariable Integer studentId) {
        try {
            List<ResultDTO> results = resultService.getResultsByStudent(studentId);
            return ResponseEntity.ok(ApiResponse.success("Results retrieved successfully", results));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to retrieve results", e.getMessage()));
        }
    }

    /**
     * GET /api/results/exam/{examId} - Get all results for an exam (Admin only)
     * @param examId exam ID
     * @return list of all results for the exam
     */
    @GetMapping("/exam/{examId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> getResultsByExam(@PathVariable Integer examId) {
        try {
            List<ResultDTO> results = resultService.getResultsByExam(examId);
            return ResponseEntity.ok(ApiResponse.success("Results retrieved successfully", results));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to retrieve results", e.getMessage()));
        }
    }
}
