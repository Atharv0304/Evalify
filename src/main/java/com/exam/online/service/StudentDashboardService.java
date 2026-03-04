package com.exam.online.service;

import com.exam.online.dto.*;
import com.exam.online.entity.*;
import com.exam.online.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
@RequiredArgsConstructor
public class StudentDashboardService {
    private final UserRepository userRepository;
    private final BatchService batchService;

    public Map<String, Object> getDashboardData(String email) {
        User student = userRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("Student not found"));

        List<BatchDTO> batches = batchService.getStudentBatches(email);

        Map<String, Object> profile = Map.of(
            "userId", student.getUserId(),
            "username", student.getUsername(),
            "email", student.getEmail(),
            "fullName", student.getFirstName() + " " + student.getLastName()
        );

        Map<String, Object> progressSummary = Map.of(
            "totalQuestionsAttempted", 0,
            "totalCorrect", 0,
            "overallAccuracy", 0.0,
            "testsCompleted", 0,
            "totalTimeSpent", 0
        );

        return Map.of(
            "profile", profile,
            "progressSummary", progressSummary,
            "recentTests", new ArrayList<>(),
            "batches", batches,
            "availableTests", new ArrayList<>()
        );
    }
}
