package com.exam.online.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PracticeAnalyticsDTO {
    private Integer userId;
    private String language;
    private String level;
    private Integer totalAttempts;
    private Integer correctAnswers;
    private Integer wrongAnswers;
    private Double accuracyPercentage;
    private Double grammarScore;
    private Double vocabularyScore;
    private String weakAreas;
    private String strongAreas;
    private List<String> improvementSuggestions;
}
