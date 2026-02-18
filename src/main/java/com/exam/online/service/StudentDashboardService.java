package com.exam.online.service;

import com.exam.online.dto.StudentDashboardDTO;
import com.exam.online.entity.*;
import com.exam.online.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StudentDashboardService {
    private final UserRepository userRepository;
    private final StudentProgressRepository progressRepository;
    private final ResultRepository resultRepository;
    private final BatchMemberRepository batchMemberRepository;
    private final BatchService batchService;

    public StudentDashboardDTO getDashboardData(Integer studentId) {
        User student = userRepository.findById(studentId)
            .orElseThrow(() -> new RuntimeException("Student not found"));

        return StudentDashboardDTO.builder()
            .profile(null)
            .progressSummary(null)
            .recentTests(new ArrayList<>())
            .batches(new ArrayList<>())
            .availableTests(new ArrayList<>())
            .build();
    }
}
