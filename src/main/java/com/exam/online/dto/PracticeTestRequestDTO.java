package com.exam.online.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PracticeTestRequestDTO {
    private String language;
    private String topic;
    private String difficulty;
    private Integer questionCount;
    private String studentEmail;
}
