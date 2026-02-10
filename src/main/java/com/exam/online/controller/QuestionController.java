package com.exam.online.controller;

import com.exam.online.dto.ApiResponse;
import com.exam.online.dto.QuestionDTO;
import com.exam.online.service.QuestionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * QuestionController - Handles question-related endpoints
 * CRUD operations for exam questions
 */
@RestController
@RequestMapping("/api/questions")
@CrossOrigin(origins = "*", maxAge = 3600)
public class QuestionController {

    @Autowired
    private QuestionService questionService;

    /**
     * POST /api/questions/exam/{examId} - Create new question (Admin only)
     * @param examId exam ID
     * @param questionDTO question details
     * @return created question
     */
    @PostMapping("/exam/{examId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> createQuestion(@PathVariable Integer examId, @RequestBody QuestionDTO questionDTO) {
        try {
            QuestionDTO createdQuestion = questionService.createQuestion(examId, questionDTO);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("Question created successfully", createdQuestion));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Failed to create question", e.getMessage()));
        }
    }

    /**
     * GET /api/questions/{questionId} - Get question by ID
     * @param questionId question ID
     * @return question details
     */
    @GetMapping("/{questionId}")
    public ResponseEntity<ApiResponse> getQuestionById(@PathVariable Integer questionId) {
        try {
            QuestionDTO question = questionService.getQuestionById(questionId);
            return ResponseEntity.ok(ApiResponse.success("Question retrieved successfully", question));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("Question not found", e.getMessage()));
        }
    }

    /**
     * GET /api/questions/exam/{examId} - Get all questions for an exam
     * @param examId exam ID
     * @return list of questions
     */
    @GetMapping("/exam/{examId}")
    public ResponseEntity<ApiResponse> getQuestionsByExam(@PathVariable Integer examId) {
        try {
            List<QuestionDTO> questions = questionService.getQuestionsByExam(examId);
            return ResponseEntity.ok(ApiResponse.success("Questions retrieved successfully", questions));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to retrieve questions", e.getMessage()));
        }
    }

    /**
     * PUT /api/questions/{questionId} - Update question (Admin only)
     * @param questionId question ID
     * @param questionDTO updated question details
     * @return updated question
     */
    @PutMapping("/{questionId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> updateQuestion(@PathVariable Integer questionId, @RequestBody QuestionDTO questionDTO) {
        try {
            QuestionDTO updatedQuestion = questionService.updateQuestion(questionId, questionDTO);
            return ResponseEntity.ok(ApiResponse.success("Question updated successfully", updatedQuestion));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Failed to update question", e.getMessage()));
        }
    }

    /**
     * DELETE /api/questions/{questionId} - Delete question (Admin only)
     * @param questionId question ID
     * @return success message
     */
    @DeleteMapping("/{questionId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> deleteQuestion(@PathVariable Integer questionId) {
        try {
            questionService.deleteQuestion(questionId);
            return ResponseEntity.ok(ApiResponse.success("Question deleted successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Failed to delete question", e.getMessage()));
        }
    }

    /**
     * GET /api/questions/count/exam/{examId} - Get question count for exam
     * @param examId exam ID
     * @return question count
     */
    @GetMapping("/count/exam/{examId}")
    public ResponseEntity<ApiResponse> getQuestionCount(@PathVariable Integer examId) {
        try {
            Integer count = questionService.getQuestionCountByExam(examId);
            return ResponseEntity.ok(ApiResponse.success("Question count retrieved", count));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to get question count", e.getMessage()));
        }
    }
}
