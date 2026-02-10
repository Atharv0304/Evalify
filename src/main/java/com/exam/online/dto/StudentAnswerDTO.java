package com.exam.online.dto;

import lombok.*;

/**
 * StudentAnswerDTO - Used for storing student's answers
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentAnswerDTO {
    private Integer answerId;
    private Integer examSessionId;
    private Integer questionId;
    private Integer studentId;
    private String selectedAnswer;
    private Boolean isCorrect;
    private Integer marksObtained;
    private Integer timeSpentSeconds;
}
