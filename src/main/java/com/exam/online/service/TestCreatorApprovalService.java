package com.exam.online.service;

import com.exam.online.dto.TestCreatorApprovalDTO;
import com.exam.online.dto.ApprovalDecisionRequest;
import com.exam.online.entity.TestCreatorApproval;
import java.util.List;

public interface TestCreatorApprovalService {
    
    /**
     * Get all pending approval requests
     */
    List<TestCreatorApprovalDTO> getPendingApprovals();
    
    /**
     * Get approval status for a specific creator
     */
    TestCreatorApprovalDTO getApprovalStatus(Integer creatorId);
    
    /**
     * Approve a test creator
     */
    TestCreatorApprovalDTO approveTestCreator(Integer creatorId, Integer adminId);
    
    /**
     * Reject a test creator
     */
    TestCreatorApprovalDTO rejectTestCreator(ApprovalDecisionRequest request, Integer adminId);
    
    /**
     * Create approval request when test creator registers
     */
    void createApprovalRequest(Integer creatorId);
    
    /**
     * Check if creator is approved
     */
    boolean isCreatorApproved(Integer creatorId);
    
    /**
     * Get all approvals
     */
    List<TestCreatorApprovalDTO> getAllApprovals();
}
