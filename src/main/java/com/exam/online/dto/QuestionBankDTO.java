package com.exam.online.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class QuestionBankDTO {
    private Integer questionBankId;
    private String questionText;
    private String questionType;
    private String optionA;
    private String optionB;
    private String optionC;
    private String optionD;
    private String correctAnswer;
    private Integer marks;
    private String difficultyLevel;
    private String language;
    private String topic;
    private String explanation;
    private Boolean isActive;
}
