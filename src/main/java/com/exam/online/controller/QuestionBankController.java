package com.exam.online.controller;

import com.exam.online.dto.ApiResponse;
import com.exam.online.dto.QuestionBankDTO;
import com.exam.online.entity.QuestionBank.QuestionType;
import com.exam.online.entity.QuestionBank.DifficultyLevel;
import com.exam.online.service.QuestionBankService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/question-bank")
@CrossOrigin(origins = "*")
public class QuestionBankController {

    @Autowired
    private QuestionBankService questionBankService;

    @GetMapping
    @PreAuthorize("hasRole('CREATOR')")
    public ResponseEntity<?> getAllQuestions() {
        List<QuestionBankDTO> questions = questionBankService.getAllQuestions();
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message("Questions retrieved successfully")
                .data(questions)
                .build());
    }

    @GetMapping("/type/{type}")
    @PreAuthorize("hasRole('CREATOR')")
    public ResponseEntity<?> getQuestionsByType(@PathVariable String type) {
        List<QuestionBankDTO> questions = questionBankService.getQuestionsByType(QuestionType.valueOf(type));
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message("Questions retrieved successfully")
                .data(questions)
                .build());
    }

    @GetMapping("/difficulty/{difficulty}")
    @PreAuthorize("hasRole('CREATOR')")
    public ResponseEntity<?> getQuestionsByDifficulty(@PathVariable String difficulty) {
        List<QuestionBankDTO> questions = questionBankService.getQuestionsByDifficulty(DifficultyLevel.valueOf(difficulty));
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message("Questions retrieved successfully")
                .data(questions)
                .build());
    }

    @GetMapping("/topic/{topic}")
    @PreAuthorize("hasRole('CREATOR')")
    public ResponseEntity<?> getQuestionsByTopic(@PathVariable String topic) {
        List<QuestionBankDTO> questions = questionBankService.getQuestionsByTopic(topic);
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message("Questions retrieved successfully")
                .data(questions)
                .build());
    }

    @GetMapping("/topics")
    @PreAuthorize("hasRole('CREATOR')")
    public ResponseEntity<?> getAllTopics() {
        List<String> topics = questionBankService.getAllTopics();
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message("Topics retrieved successfully")
                .data(topics)
                .build());
    }

    @GetMapping("/languages")
    @PreAuthorize("hasRole('CREATOR')")
    public ResponseEntity<?> getAllLanguages() {
        List<String> languages = questionBankService.getAllLanguages();
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message("Languages retrieved successfully")
                .data(languages)
                .build());
    }

    @GetMapping("/language/{language}")
    @PreAuthorize("hasRole('CREATOR')")
    public ResponseEntity<?> getQuestionsByLanguage(@PathVariable String language) {
        List<QuestionBankDTO> questions = questionBankService.getQuestionsByLanguage(language);
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message("Questions retrieved successfully")
                .data(questions)
                .build());
    }

    @GetMapping("/random")
    @PreAuthorize("hasRole('CREATOR')")
    public ResponseEntity<?> getRandomQuestions(@RequestParam int count) {
        List<QuestionBankDTO> questions = questionBankService.getRandomQuestions(count);
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message("Random questions retrieved successfully")
                .data(questions)
                .build());
    }

    @GetMapping("/random/type/{type}")
    @PreAuthorize("hasRole('CREATOR')")
    public ResponseEntity<?> getRandomQuestionsByType(@PathVariable String type, @RequestParam int count) {
        List<QuestionBankDTO> questions = questionBankService.getRandomQuestionsByType(QuestionType.valueOf(type), count);
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message("Random questions retrieved successfully")
                .data(questions)
                .build());
    }

    @PostMapping
    @PreAuthorize("hasRole('CREATOR')")
    public ResponseEntity<?> createQuestion(@RequestBody QuestionBankDTO dto) {
        QuestionBankDTO created = questionBankService.createQuestion(dto);
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message("Question created successfully")
                .data(created)
                .build());
    }

    @PostMapping("/bulk")
    @PreAuthorize("hasRole('CREATOR')")
    public ResponseEntity<?> bulkCreateQuestions(@RequestBody List<QuestionBankDTO> questions) {
        int count = 0;
        for (QuestionBankDTO dto : questions) {
            try {
                questionBankService.createQuestion(dto);
                count++;
            } catch (Exception e) {
                System.err.println("Failed to create question: " + e.getMessage());
            }
        }
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message(count + " questions created successfully")
                .data(count)
                .build());
    }
}
