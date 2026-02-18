package com.exam.online.controller;

import com.exam.online.dto.QuestionBankDTO;
import com.exam.online.entity.QuestionBank;
import com.exam.online.entity.User;
import com.exam.online.repository.UserRepository;
import com.exam.online.service.QuestionBankService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/question-bank")
@RequiredArgsConstructor
public class QuestionBankController {
    private final QuestionBankService questionBankService;
    private final UserRepository userRepository;

    @PostMapping
    public ResponseEntity<?> addQuestion(@RequestBody QuestionBankDTO dto, Authentication auth) {
        User user = userRepository.findByUsername(auth.getName())
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        QuestionBank questionBank = QuestionBank.builder()
            .creatorId(user.getUserId())
            .language(dto.getLanguage())
            .questionText(dto.getQuestionText())
            .questionType(com.exam.online.entity.Question.QuestionType.MULTIPLE_CHOICE)
            .optionA(dto.getOptionA())
            .optionB(dto.getOptionB())
            .optionC(dto.getOptionC())
            .optionD(dto.getOptionD())
            .correctAnswer(dto.getCorrectAnswer())
            .marks(dto.getMarks())
            .build();
        
        QuestionBank saved = questionBankService.addQuestion(questionBank);
        return ResponseEntity.ok(Map.of("message", "Question added", "questionBankId", saved.getQuestionBankId()));
    }

    @GetMapping("/language/{language}")
    public ResponseEntity<?> getQuestions(@PathVariable String language, Authentication auth) {
        try {
            User user = userRepository.findByUsername(auth.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
            
            List<QuestionBank> questions = questionBankService.getQuestionsByLanguage(user.getUserId(), language);
            return ResponseEntity.ok(questions);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage(), "questions", List.of()));
        }
    }

    @GetMapping("/count/{language}")
    public ResponseEntity<?> getCount(@PathVariable String language, Authentication auth) {
        User user = userRepository.findByUsername(auth.getName())
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        Long count = questionBankService.getQuestionCount(user.getUserId(), language);
        return ResponseEntity.ok(Map.of("language", language, "count", count, "remaining", 100 - count));
    }

    @DeleteMapping("/{questionBankId}")
    public ResponseEntity<?> deleteQuestion(@PathVariable Integer questionBankId) {
        questionBankService.deleteQuestion(questionBankId);
        return ResponseEntity.ok(Map.of("message", "Question deleted"));
    }
}
