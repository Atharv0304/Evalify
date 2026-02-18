package com.exam.online.dto;

import lombok.*;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateExamWithQuestionsDTO {
    private String examName;
    private String description;
    private String subject;
    private Integer durationMinutes;
    private Integer passingPercentage;
    private String language;
    private List<Integer> selectedQuestionBankIds;
}
