package com.exam.online.controller;

import com.exam.online.dto.PracticeQuestionDTO;
import com.exam.online.dto.PracticeSessionRequest;
import com.exam.online.service.AIQuestionGeneratorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/practice/ai")
public class AIPracticeController {
    
    @Autowired
    private AIQuestionGeneratorService aiQuestionService;
    
    @PostMapping("/start")
    public ResponseEntity<Map<String, Object>> startAISession(@RequestBody PracticeSessionRequest request) {
        try {
            String userId = "student1"; // Get from JWT in production
            Map<String, Object> response = aiQuestionService.generatePracticeSession(request, userId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false, 
                "message", e.getMessage()
            ));
        }
    }
    
    @GetMapping("/question/{sessionId}/{questionIndex}")
    public ResponseEntity<PracticeQuestionDTO> getAIQuestion(
            @PathVariable String sessionId,
            @PathVariable int questionIndex) {
        try {
            PracticeQuestionDTO question = aiQuestionService.getQuestion(sessionId, questionIndex);
            return ResponseEntity.ok(question);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @PostMapping("/check-answer")
    public ResponseEntity<Map<String, Object>> checkAIAnswer(@RequestBody Map<String, Object> request) {
        try {
            String sessionId = (String) request.get("sessionId");
            int questionIndex = (Integer) request.get("questionIndex");
            String userAnswer = (String) request.get("userAnswer");
            
            Map<String, Object> result = aiQuestionService.checkAnswer(sessionId, questionIndex, userAnswer);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false, 
                "message", e.getMessage()
            ));
        }
    }
    
    @DeleteMapping("/end/{sessionId}")
    public ResponseEntity<Map<String, Object>> endAISession(@PathVariable String sessionId) {
        aiQuestionService.endSession(sessionId);
        return ResponseEntity.ok(Map.of("success", true, "message", "Session ended"));
    }
}
