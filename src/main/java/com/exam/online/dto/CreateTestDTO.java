package com.exam.online.dto;

import lombok.*;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateTestDTO {
    private String testName;
    private String testPassword;
    private List<String> allowedEmails;
    private Integer marksPerQuestion;
    private Integer durationHours;
}
