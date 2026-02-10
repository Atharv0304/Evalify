package com.exam.online.controller;

import com.exam.online.dto.*;
import com.exam.online.service.TestCreatorApprovalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/approvals")
@PreAuthorize("hasRole('ADMIN')")
@CrossOrigin(origins = "*", maxAge = 3600)
public class AdminApprovalController {
    
    @Autowired
    private TestCreatorApprovalService approvalService;
    
    /**
     * Get all pending test creator approvals
     * Admin view for reviewing and deciding on test creator registrations
     */
    @GetMapping("/pending")
    public ResponseEntity<?> getPendingApprovals() {
        List<TestCreatorApprovalDTO> pendingApprovals = approvalService.getPendingApprovals();
        return ResponseEntity.ok(
                ApiResponse.builder()
                        .success(true)
                        .message("Pending approvals retrieved successfully")
                        .data(pendingApprovals)
                        .build()
        );
    }
    
    /**
     * Get all approval records (pending, approved, rejected)
     */
    @GetMapping("/all")
    public ResponseEntity<?> getAllApprovals() {
        List<TestCreatorApprovalDTO> allApprovals = approvalService.getAllApprovals();
        return ResponseEntity.ok(
                ApiResponse.builder()
                        .success(true)
                        .message("All approvals retrieved successfully")
                        .data(allApprovals)
                        .build()
        );
    }
    
    /**
     * Get specific approval by creator ID
     */
    @GetMapping("/creator/{creatorId}")
    public ResponseEntity<?> getApprovalStatus(@PathVariable Integer creatorId) {
        TestCreatorApprovalDTO approval = approvalService.getApprovalStatus(creatorId);
        return ResponseEntity.ok(
                ApiResponse.builder()
                        .success(true)
                        .message("Approval status retrieved successfully")
                        .data(approval)
                        .build()
        );
    }
    
    /**
     * Approve a test creator
     * Allows them to create and manage tests
     */
    @PostMapping("/{creatorId}/approve")
    public ResponseEntity<?> approveTestCreator(@PathVariable Integer creatorId) {
        String adminUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        
        // In a real system, get actual admin user ID from service
        Integer adminId = 1; // Placeholder - should fetch from UserService
        
        TestCreatorApprovalDTO approval = approvalService.approveTestCreator(creatorId, adminId);
        
        return ResponseEntity.ok(
                ApiResponse.builder()
                        .success(true)
                        .message("Test creator approved successfully")
                        .data(approval)
                        .build()
        );
    }
    
    /**
     * Approve multiple test creators in bulk
     */
    @PostMapping("/approve-bulk")
    public ResponseEntity<?> approveMultipleCreators(@RequestBody Map<String, Object> request) {
        @SuppressWarnings("unchecked")
        List<Integer> creatorIds = (List<Integer>) request.get("creatorIds");
        String adminUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        Integer adminId = 1; // Placeholder
        
        List<TestCreatorApprovalDTO> approved = creatorIds.stream()
                .map(id -> approvalService.approveTestCreator(id, adminId))
                .toList();
        
        return ResponseEntity.ok(
                ApiResponse.builder()
                        .success(true)
                        .message(approved.size() + " test creators approved successfully")
                        .data(approved)
                        .build()
        );
    }
    
    /**
     * Reject a test creator with a reason
     * Prevents them from creating tests and sends explanation
     */
    @PostMapping("/{creatorId}/reject")
    public ResponseEntity<?> rejectTestCreator(
            @PathVariable Integer creatorId,
            @RequestBody ApprovalDecisionRequest request) {
        
        String adminUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        Integer adminId = 1; // Placeholder - should fetch from UserService
        
        // Override the creatorId from path parameter
        request.setCreatorId(creatorId);
        
        TestCreatorApprovalDTO approval = approvalService.rejectTestCreator(request, adminId);
        
        return ResponseEntity.ok(
                ApiResponse.builder()
                        .success(true)
                        .message("Test creator rejected successfully")
                        .data(approval)
                        .build()
        );
    }
    
    /**
     * Get statistics about test creator approvals
     */
    @GetMapping("/statistics")
    public ResponseEntity<?> getApprovalStatistics() {
        List<TestCreatorApprovalDTO> pendingApprovals = approvalService.getPendingApprovals();
        List<TestCreatorApprovalDTO> allApprovals = approvalService.getAllApprovals();
        
        long pending = pendingApprovals.size();
        long approved = allApprovals.stream()
                .filter(a -> a.getStatus() != null && a.getStatus().equals("APPROVED"))
                .count();
        long rejected = allApprovals.stream()
                .filter(a -> a.getStatus() != null && a.getStatus().equals("REJECTED"))
                .count();
        
        Map<String, Object> stats = Map.of(
                "total", allApprovals.size(),
                "pending", pending,
                "approved", approved,
                "rejected", rejected
        );
        
        return ResponseEntity.ok(
                ApiResponse.builder()
                        .success(true)
                        .message("Approval statistics retrieved successfully")
                        .data(stats)
                        .build()
        );
    }
}
