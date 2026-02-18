package com.exam.online.dto;

import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TestInvitationResponse {
    private Integer invitationId;
    private Integer examId;
    private String examTitle;
    private String candidateEmail;
    private String candidateName;
    private String accessToken;
    private String invitationStatus;
    private LocalDateTime sentAt;
    private LocalDateTime expiresAt;
    private String testLink;
}

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
class BulkInvitationResponse {
    private Integer totalInvitations;
    private Integer successCount;
    private Integer failureCount;
    private List<InvitationResult> results;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class InvitationResult {
        private String email;
        private String name;
        private Boolean success;
        private String message;
        private String accessToken;
    }
}
