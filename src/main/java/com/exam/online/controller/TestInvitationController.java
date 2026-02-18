package com.exam.online.controller;

import com.exam.online.dto.ApiResponse;
import com.exam.online.dto.TestInvitationRequest;
import com.exam.online.dto.TestInvitationResponse;
import com.exam.online.service.TestInvitationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/invitations")
@RequiredArgsConstructor
public class TestInvitationController {
    
    private final TestInvitationService invitationService;
    
    /**
     * Send test invitations to multiple candidates
     * POST /api/invitations/send
     */
    @PostMapping("/send")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEST_CREATOR')")
    public ResponseEntity<ApiResponse> sendInvitations(
            @Valid @RequestBody TestInvitationRequest request) {
        
        List<TestInvitationResponse> responses = invitationService.sendBulkInvitations(request);
        
        long successCount = responses.stream()
            .filter(r -> !"FAILED".equals(r.getInvitationStatus()))
            .count();
        
        return ResponseEntity.ok(ApiResponse.builder()
            .success(true)
            .message(String.format("Sent %d/%d invitations successfully", 
                successCount, responses.size()))
            .data(responses)
            .build());
    }
    
    /**
     * Get all invitations for a specific exam
     * GET /api/invitations/exam/{examId}
     */
    @GetMapping("/exam/{examId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEST_CREATOR')")
    public ResponseEntity<ApiResponse> getExamInvitations(@PathVariable Integer examId) {
        List<TestInvitationResponse> invitations = 
            invitationService.getInvitationsByExam(examId);
        
        return ResponseEntity.ok(ApiResponse.builder()
            .success(true)
            .message("Invitations retrieved successfully")
            .data(invitations)
            .build());
    }
    
    /**
     * Revoke an invitation
     * DELETE /api/invitations/{invitationId}
     */
    @DeleteMapping("/{invitationId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEST_CREATOR')")
    public ResponseEntity<ApiResponse> revokeInvitation(@PathVariable Integer invitationId) {
        invitationService.revokeInvitation(invitationId);
        
        return ResponseEntity.ok(ApiResponse.builder()
            .success(true)
            .message("Invitation revoked successfully")
            .build());
    }
    
    /**
     * Validate access token (public endpoint)
     * GET /api/invitations/validate/{token}
     */
    @GetMapping("/validate/{token}")
    public ResponseEntity<ApiResponse> validateToken(@PathVariable String token) {
        try {
            invitationService.validateAccessToken(token);
            return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message("Access token is valid")
                .build());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.builder()
                .success(false)
                .message(e.getMessage())
                .build());
        }
    }
}
