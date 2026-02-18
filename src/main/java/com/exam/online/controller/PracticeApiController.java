package com.exam.online.controller;

import com.exam.online.dto.PracticeQuestionDTO;
import com.exam.online.dto.PracticeSessionRequest;
import com.exam.online.service.PracticeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/practice")
public class PracticeApiController {
    
    @Autowired
    private PracticeService practiceService;
    
    @PostMapping("/start")
    public ResponseEntity<Map<String, Object>> startSession(@RequestBody PracticeSessionRequest request) {
        try {
            String userId = "student1"; // Get from JWT token in production
            Map<String, Object> response = practiceService.startPracticeSession(request, userId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }
    
    @GetMapping("/question/{sessionId}/{questionIndex}")
    public ResponseEntity<PracticeQuestionDTO> getQuestion(
            @PathVariable String sessionId,
            @PathVariable int questionIndex) {
        try {
            PracticeQuestionDTO question = practiceService.getQuestion(sessionId, questionIndex);
            return ResponseEntity.ok(question);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @PostMapping("/check-answer")
    public ResponseEntity<Map<String, Object>> checkAnswer(@RequestBody Map<String, Object> request) {
        try {
            String sessionId = (String) request.get("sessionId");
            int questionIndex = (Integer) request.get("questionIndex");
            String userAnswer = (String) request.get("userAnswer");
            
            Map<String, Object> result = practiceService.checkAnswer(sessionId, questionIndex, userAnswer);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }
    
    @GetMapping("/topics/{language}")
    public ResponseEntity<List<String>> getTopics(@PathVariable String language) {
        List<String> topics = practiceService.getTopicsByLanguage(language);
        return ResponseEntity.ok(topics);
    }
    
    @DeleteMapping("/end/{sessionId}")
    public ResponseEntity<Map<String, Object>> endSession(@PathVariable String sessionId) {
        practiceService.endSession(sessionId);
        return ResponseEntity.ok(Map.of("success", true, "message", "Session ended"));
    }
    
    @GetMapping("/questions/count")
    public ResponseEntity<Map<String, Object>> getQuestionsCount() {
        Map<String, Object> counts = practiceService.getQuestionsCountByLanguage();
        return ResponseEntity.ok(counts);
    }
}
