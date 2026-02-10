package com.exam.online.dto;

import com.exam.online.entity.StudentInvitation;
import lombok.*;
import java.time.LocalDateTime;

/**
 * StudentInvitationDTO - Data transfer object for student invitations
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentInvitationDTO {
    private Integer invitationId;
    private Integer examId;
    private String examName;
    private String studentEmail;
    private String testPassword;
    private StudentInvitation.InvitationStatus status;
    private Integer invitedById;
    private String invitedByUsername;
    private LocalDateTime acceptedAt;
    private LocalDateTime createdAt;
}
