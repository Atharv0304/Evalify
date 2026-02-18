package com.exam.online.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TestInvitationRequest {
    
    @NotNull(message = "Exam ID is required")
    private Integer examId;
    
    @NotEmpty(message = "At least one candidate email is required")
    private List<CandidateInfo> candidates;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CandidateInfo {
        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        private String email;
        
        @NotBlank(message = "Name is required")
        private String name;
    }
}
