package com.exam.online.dto;

import lombok.*;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentDashboardDTO {
    private UserProfileDTO profile;
    private ProgressSummaryDTO progressSummary;
    private List<RecentTestDTO> recentTests;
    private List<BatchDTO> batches;
    private List<AvailableTestDTO> availableTests;
}

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
class UserProfileDTO {
    private Integer userId;
    private String username;
    private String email;
    private String fullName;
    private String profileImage;
    private String bio;
}

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
class ProgressSummaryDTO {
    private Integer totalQuestionsAttempted;
    private Integer totalCorrect;
    private Double overallAccuracy;
    private Integer totalTimeSpent;
    private Integer testsCompleted;
}

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
class RecentTestDTO {
    private Integer testId;
    private String testName;
    private Integer score;
    private Integer totalMarks;
    private Double percentage;
    private String status;
    private String completedAt;
}

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
class AvailableTestDTO {
    private Integer testId;
    private String testName;
    private String description;
    private Integer totalQuestions;
    private Integer durationMinutes;
    private String batchName;
}
