package com.exam.online.dto;

import lombok.*;

/**
 * QuestionDTO - Used for question-related API requests/responses
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class QuestionDTO {
    private Integer questionId;
    private Integer examId;
    private String questionText;
    private String questionType;
    private String optionA;
    private String optionB;
    private String optionC;
    private String optionD;
    private String correctAnswer;
    private Integer marks;
    private String difficultyLevel;
    private Integer questionNumber;
    private Boolean isActive;
}
