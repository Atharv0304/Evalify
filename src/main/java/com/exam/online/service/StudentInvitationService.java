package com.exam.online.service;

import com.exam.online.dto.StudentInvitationDTO;
import java.util.List;

public interface StudentInvitationService {
    
    /**
     * Send invitation to student for a test
     */
    StudentInvitationDTO sendInvitation(Integer examId, String studentEmail, String testPassword, Integer creatorId);
    
    /**
     * Get all invitations for a specific exam
     */
    List<StudentInvitationDTO> getExamInvitations(Integer examId);
    
    /**
     * Get all invitations sent to a student email
     */
    List<StudentInvitationDTO> getStudentInvitations(String studentEmail);
    
    /**
     * Accept invitation (when student logs in with email and test password)
     */
    StudentInvitationDTO acceptInvitation(Integer examId, String studentEmail);
    
    /**
     * Verify test password for exam
     */
    boolean verifyTestPassword(Integer examId, String studentEmail, String testPassword);
    
    /**
     * Get invitation details
     */
    StudentInvitationDTO getInvitation(Integer invitationId);
    
    /**
     * Delete/revoke invitation
     */
    void revokeInvitation(Integer invitationId);
    
    /**
     * Get count of accepted invitations for exam
     */
    long getAcceptedInvitationsCount(Integer examId);
}
