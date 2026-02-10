package com.exam.online.dto;

import lombok.Data;
import java.util.List;

@Data
public class PracticeSessionRequest {
    private String practiceType; // PROGRAMMING or APTITUDE
    private String language;
    private List<String> topics;
    private String difficulty; // EASY, MEDIUM, HARD
    private Integer questionCount;
}
