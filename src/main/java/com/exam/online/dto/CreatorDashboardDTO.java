package com.exam.online.dto;

import lombok.*;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreatorDashboardDTO {
    private CreatorStatsDTO stats;
    private List<BatchDTO> recentBatches;
    private List<TestSummaryDTO> recentTests;
    private List<StudentPerformanceDTO> topStudents;
}

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
class CreatorStatsDTO {
    private Integer totalBatches;
    private Integer totalStudents;
    private Integer totalTests;
    private Integer totalQuestions;
    private Double averageTestScore;
}

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
class TestSummaryDTO {
    private Integer testId;
    private String testName;
    private Integer totalQuestions;
    private Integer studentsAttempted;
    private Double averageScore;
    private String createdAt;
}

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
class StudentPerformanceDTO {
    private Integer studentId;
    private String studentName;
    private String email;
    private Integer testsCompleted;
    private Double averageScore;
    private Double improvementRate;
}
