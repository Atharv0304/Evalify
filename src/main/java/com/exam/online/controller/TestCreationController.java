package com.exam.online.controller;

import com.exam.online.dto.AddQuestionDTO;
import com.exam.online.dto.CreateTestDTO;
import com.exam.online.service.TestCreationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/test-creation")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class TestCreationController {
    private final TestCreationService testCreationService;

    @PostMapping("/create")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEST_CREATOR', 'CREATOR')")
    public ResponseEntity<?> createTest(@RequestBody CreateTestDTO dto, Authentication auth) {
        try {
            String usernameOrEmail = auth.getName();
            System.out.println("Creating test for user: " + usernameOrEmail);
            Map<String, Object> response = testCreationService.createTestByUsername(dto, usernameOrEmail);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/add-question")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEST_CREATOR', 'CREATOR')")
    public ResponseEntity<?> addQuestion(@RequestBody AddQuestionDTO dto, @RequestParam Integer marksPerQuestion) {
        Map<String, Object> response = testCreationService.addQuestion(dto, marksPerQuestion);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/complete/{examId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEST_CREATOR', 'CREATOR')")
    public ResponseEntity<?> completeTest(@PathVariable Integer examId) {
        Map<String, Object> response = testCreationService.completeTest(examId);
        return ResponseEntity.ok(response);
    }
}
