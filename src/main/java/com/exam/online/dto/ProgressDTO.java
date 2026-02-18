package com.exam.online.dto;

import lombok.*;
import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProgressDTO {
    private String language;
    private String topic;
    private String difficulty;
    private Integer totalAttempted;
    private Integer totalCorrect;
    private Double accuracyPercentage;
    private Integer totalTimeSpent;
    private String lastPracticed;
}

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
class ProgressChartDTO {
    private List<String> dates;
    private List<Integer> scores;
    private List<Double> accuracyTrend;
    private Map<String, Integer> topicWiseProgress;
    private Map<String, Double> languageWiseAccuracy;
}
