package com.exam.online.controller;

import com.exam.online.dto.ApiResponse;
import com.exam.online.dto.PracticeTestRequestDTO;
import com.exam.online.service.PracticeTestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/practice")
@CrossOrigin(origins = "*")
public class PracticeTestController {

    @Autowired
    private PracticeTestService practiceTestService;

    /**
     * Generate AI-powered practice test
     * POST /api/practice/generate
     */
    @PostMapping("/generate")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<?> generatePracticeTest(
            @RequestBody PracticeTestRequestDTO request,
            Authentication auth) {
        
        try {
            request.setStudentEmail(auth.getName());
            
            Map<String, Object> practiceTest = practiceTestService.generatePracticeTest(request);
            
            return ResponseEntity.ok(ApiResponse.builder()
                    .success(true)
                    .message("Practice test generated successfully")
                    .data(practiceTest)
                    .build());
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(ApiResponse.builder()
                    .success(false)
                    .message("Error: " + e.getMessage())
                    .build());
        }
    }

    /**
     * Submit practice test answers
     * POST /api/practice/submit/{sessionId}
     */
    @PostMapping("/submit/{sessionId}")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<?> submitPracticeTest(
            @PathVariable String sessionId,
            @RequestBody Map<String, String> answers) {
        
        Map<String, Object> result = practiceTestService.submitPracticeTest(sessionId, answers);
        
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message("Practice test submitted successfully")
                .data(result)
                .build());
    }

    /**
     * Get practice test history
     * GET /api/practice/history
     */
    @GetMapping("/history")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<?> getPracticeHistory(Authentication auth) {
        
        List<Map<String, Object>> history = practiceTestService.getPracticeHistory(auth.getName());
        
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message("Practice history retrieved successfully")
                .data(history)
                .build());
    }

    /**
     * Get available topics for a language
     * GET /api/practice/topics/{language}
     */
    @GetMapping("/topics/{language}")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<?> getTopicsByLanguage(@PathVariable String language) {
        
        Map<String, List<String>> topics = Map.of(
            "Java", List.of("Data Types", "OOP", "Collections", "Exception Handling", "Multithreading", "Streams", "JDBC"),
            "Python", List.of("Data Types", "Functions", "OOP", "Modules", "File Handling", "Libraries", "Django"),
            "JavaScript", List.of("Variables", "Functions", "DOM", "ES6", "Async", "Objects", "React"),
            "SQL", List.of("SELECT", "Joins", "Aggregation", "Constraints", "Indexes", "Transactions", "Subqueries"),
            "C++", List.of("Pointers", "OOP", "STL", "Memory Management", "Templates", "Inheritance"),
            "C", List.of("Pointers", "Arrays", "Structures", "File Handling", "Memory", "Functions")
        );
        
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message("Topics retrieved successfully")
                .data(topics.getOrDefault(language, List.of()))
                .build());
    }
}
