package com.exam.online.dto;

import lombok.Data;

@Data
public class PracticeQuestionDTO {
    private Long id;
    private String questionText;
    private String optionA;
    private String optionB;
    private String optionC;
    private String optionD;
    private String correctAnswer;
    private String explanation;
    private String language;
    private String topic;
    private String difficulty;
    private String questionType;
    private Integer currentQuestion;
    private Integer totalQuestions;
}
