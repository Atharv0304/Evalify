package com.exam.online.controller;

import com.exam.online.dto.ApiResponse;
import com.exam.online.dto.QuestionBankDTO;
import com.exam.online.service.QuestionBankService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/creator/test")
@CrossOrigin(origins = "*")
public class CreatorTestController {

    @Autowired
    private QuestionBankService questionBankService;

    /**
     * Get random questions from database for creator test
     * POST /api/creator/test/random-questions
     */
    @PostMapping("/random-questions")
    @PreAuthorize("hasRole('CREATOR')")
    public ResponseEntity<?> getRandomQuestions(@RequestBody Map<String, Object> request) {
        
        String language = (String) request.get("language");
        String difficulty = (String) request.get("difficulty");
        Integer count = (Integer) request.get("count");
        
        List<QuestionBankDTO> allQuestions;
        
        // Filter by language and difficulty if provided
        if (difficulty != null && !difficulty.isEmpty()) {
            allQuestions = questionBankService.getQuestionsByDifficulty(
                com.exam.online.entity.QuestionBank.DifficultyLevel.valueOf(difficulty)
            );
            // Further filter by language
            allQuestions = allQuestions.stream()
                .filter(q -> q.getLanguage().equals(language))
                .toList();
        } else {
            allQuestions = questionBankService.getQuestionsByLanguage(language);
        }
        
        // Shuffle and limit
        Collections.shuffle(allQuestions);
        List<QuestionBankDTO> selectedQuestions = allQuestions.stream()
            .limit(count)
            .toList();
        
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message(selectedQuestions.size() + " questions selected randomly")
                .data(Map.of(
                    "questions", selectedQuestions,
                    "totalSelected", selectedQuestions.size(),
                    "totalAvailable", allQuestions.size()
                ))
                .build());
    }

    /**
     * Get question statistics for creator
     * GET /api/creator/test/stats
     */
    @GetMapping("/stats")
    @PreAuthorize("hasRole('CREATOR')")
    public ResponseEntity<?> getQuestionStats() {
        
        List<String> languages = questionBankService.getAllLanguages();
        
        Map<String, Object> stats = new java.util.HashMap<>();
        
        for (String lang : languages) {
            List<QuestionBankDTO> langQuestions = questionBankService.getQuestionsByLanguage(lang);
            
            long easy = langQuestions.stream().filter(q -> "EASY".equals(q.getDifficultyLevel())).count();
            long medium = langQuestions.stream().filter(q -> "MEDIUM".equals(q.getDifficultyLevel())).count();
            long hard = langQuestions.stream().filter(q -> "HARD".equals(q.getDifficultyLevel())).count();
            
            stats.put(lang, Map.of(
                "total", langQuestions.size(),
                "easy", easy,
                "medium", medium,
                "hard", hard
            ));
        }
        
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message("Question statistics retrieved")
                .data(stats)
                .build());
    }

    /**
     * Preview random questions before creating test
     * GET /api/creator/test/preview
     */
    @GetMapping("/preview")
    @PreAuthorize("hasRole('CREATOR')")
    public ResponseEntity<?> previewRandomQuestions(
            @RequestParam String language,
            @RequestParam(required = false) String difficulty,
            @RequestParam(defaultValue = "10") Integer count) {
        
        List<QuestionBankDTO> questions;
        
        if (difficulty != null && !difficulty.isEmpty()) {
            questions = questionBankService.getRandomQuestionsByType(
                com.exam.online.entity.QuestionBank.QuestionType.MULTIPLE_CHOICE,
                count
            );
        } else {
            questions = questionBankService.getRandomQuestions(count);
        }
        
        // Filter by language
        questions = questions.stream()
            .filter(q -> q.getLanguage().equals(language))
            .limit(count)
            .toList();
        
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message("Preview questions")
                .data(questions)
                .build());
    }
}
