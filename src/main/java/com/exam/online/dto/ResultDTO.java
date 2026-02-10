package com.exam.online.dto;

import lombok.*;
import java.time.LocalDateTime;

/**
 * ResultDTO - Used for exam results API responses
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResultDTO {
    private Integer resultId;
    private Integer examId;
    private String examName;
    private Integer studentId;
    private String studentName;
    private Integer totalMarks;
    private Integer obtainedMarks;
    private Double percentage;
    private String status;
    private Integer totalQuestions;
    private Integer correctAnswers;
    private Integer wrongAnswers;
    private Integer attempts;
    private LocalDateTime submittedAt;
}
