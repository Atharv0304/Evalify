package com.exam.online.dto;

import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

/**
 * ExamDTO - Used for exam-related API requests/responses
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExamDTO {
    private Integer examId;
    private String examName;
    private String description;
    private String subject;
    private Integer totalQuestions;
    private Integer durationMinutes;
    private Integer totalMarks;
    private Integer passingPercentage;
    private String createdByUsername;
    private Boolean isPublished;
    private Boolean isActive;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private LocalDateTime createdAt;
    private List<QuestionDTO> questions;
}
