package com.exam.online.dto;

import lombok.*;

/**
 * ApprovalDecisionRequest - Admin's decision on test creator approval
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApprovalDecisionRequest {
    private Integer creatorId;
    private boolean approved;
    private String rejectionReason;  // Only if rejected
}
