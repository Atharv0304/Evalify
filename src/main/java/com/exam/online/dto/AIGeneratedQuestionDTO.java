package com.exam.online.dto;

import lombok.*;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AIGeneratedQuestionDTO {
    private String questionText;
    private String optionA;
    private String optionB;
    private String optionC;
    private String optionD;
    private String correctAnswer;
    private Integer marks;
    private String explanation;
}

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
class PracticeTestResponseDTO {
    private String sessionId;
    private String language;
    private String topic;
    private String difficulty;
    private Integer totalQuestions;
    private Integer totalMarks;
    private List<AIGeneratedQuestionDTO> questions;
}
