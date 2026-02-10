package com.exam.online.dto;

import com.exam.online.entity.TestCreatorApproval;
import lombok.*;
import java.time.LocalDateTime;

/**
 * TestCreatorApprovalDTO - Data transfer object for test creator approvals
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TestCreatorApprovalDTO {
    private Integer approvalId;
    private Integer creatorId;
    private String creatorUsername;
    private String creatorEmail;
    private String creatorName;
    private TestCreatorApproval.ApprovalStatus status;
    private String approvedByUsername;
    private LocalDateTime approvalDate;
    private String rejectionReason;
    private LocalDateTime createdAt;
}
