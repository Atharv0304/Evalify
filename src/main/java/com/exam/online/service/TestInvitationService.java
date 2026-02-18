package com.exam.online.service;

import com.exam.online.dto.TestInvitationRequest;
import com.exam.online.dto.TestInvitationResponse;
import com.exam.online.entity.Exam;
import com.exam.online.entity.TestInvitation;
import com.exam.online.repository.ExamRepository;
import com.exam.online.repository.TestInvitationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class TestInvitationService {
    
    private final TestInvitationRepository invitationRepository;
    private final ExamRepository examRepository;
    private final EmailService emailService;
    private final SecureRandom secureRandom = new SecureRandom();
    
    @Transactional
    public List<TestInvitationResponse> sendBulkInvitations(TestInvitationRequest request) {
        Exam exam = examRepository.findById(request.getExamId())
            .orElseThrow(() -> new RuntimeException("Exam not found"));
        
        if (exam.getStartDate() == null || exam.getEndDate() == null) {
            throw new RuntimeException("Exam must have start and end dates");
        }
        
        List<TestInvitationResponse> responses = new ArrayList<>();
        
        for (TestInvitationRequest.CandidateInfo candidate : request.getCandidates()) {
            try {
                TestInvitationResponse response = createAndSendInvitation(exam, candidate);
                responses.add(response);
            } catch (Exception e) {
                log.error("Failed to send invitation to: {}", candidate.getEmail(), e);
                responses.add(TestInvitationResponse.builder()
                    .candidateEmail(candidate.getEmail())
                    .candidateName(candidate.getName())
                    .invitationStatus("FAILED")
                    .build());
            }
        }
        
        return responses;
    }
    
    private TestInvitationResponse createAndSendInvitation(
            Exam exam, 
            TestInvitationRequest.CandidateInfo candidate) {
        
        // Check if invitation already exists
        if (invitationRepository.existsByExam_ExamIdAndCandidateEmail(
                exam.getExamId(), candidate.getEmail())) {
            throw new RuntimeException("Invitation already sent to: " + candidate.getEmail());
        }
        
        // Generate unique access token
        String accessToken = generateAccessToken();
        
        // Create invitation
        TestInvitation invitation = TestInvitation.builder()
            .exam(exam)
            .candidateEmail(candidate.getEmail())
            .candidateName(candidate.getName())
            .accessToken(accessToken)
            .invitationStatus(TestInvitation.InvitationStatus.PENDING)
            .expiresAt(exam.getEndDate())
            .build();
        
        invitation = invitationRepository.save(invitation);
        
        // Send email asynchronously
        try {
            emailService.sendTestInvitation(invitation, exam);
            invitation.setInvitationStatus(TestInvitation.InvitationStatus.SENT);
            invitation.setSentAt(LocalDateTime.now());
            invitationRepository.save(invitation);
        } catch (Exception e) {
            log.error("Failed to send email", e);
        }
        
        return mapToResponse(invitation, exam);
    }
    
    private String generateAccessToken() {
        byte[] randomBytes = new byte[32];
        secureRandom.nextBytes(randomBytes);
        return Base64.getUrlEncoder()
            .withoutPadding()
            .encodeToString(randomBytes);
    }
    
    public TestInvitation validateAccessToken(String token) {
        TestInvitation invitation = invitationRepository.findByAccessToken(token)
            .orElseThrow(() -> new RuntimeException("Invalid access token"));
        
        LocalDateTime now = LocalDateTime.now();
        Exam exam = invitation.getExam();
        
        // Check if invitation is expired
        if (now.isAfter(invitation.getExpiresAt())) {
            invitation.setInvitationStatus(TestInvitation.InvitationStatus.EXPIRED);
            invitationRepository.save(invitation);
            throw new RuntimeException("Invitation has expired");
        }
        
        // Check if test window has started
        if (exam.getStartDate() != null && now.isBefore(exam.getStartDate())) {
            throw new RuntimeException("Test has not started yet. Please wait until: " + 
                exam.getStartDate());
        }
        
        // Check if test window has ended
        if (exam.getEndDate() != null && now.isAfter(exam.getEndDate())) {
            throw new RuntimeException("Test window has closed");
        }
        
        // Mark as accessed
        if (invitation.getAccessedAt() == null) {
            invitation.setAccessedAt(now);
            invitation.setInvitationStatus(TestInvitation.InvitationStatus.ACCEPTED);
            invitationRepository.save(invitation);
        }
        
        return invitation;
    }
    
    public List<TestInvitationResponse> getInvitationsByExam(Integer examId) {
        Exam exam = examRepository.findById(examId)
            .orElseThrow(() -> new RuntimeException("Exam not found"));
        
        List<TestInvitation> invitations = invitationRepository.findByExam_ExamId(examId);
        return invitations.stream()
            .map(inv -> mapToResponse(inv, exam))
            .toList();
    }
    
    @Transactional
    public void revokeInvitation(Integer invitationId) {
        TestInvitation invitation = invitationRepository.findById(invitationId)
            .orElseThrow(() -> new RuntimeException("Invitation not found"));
        
        invitation.setInvitationStatus(TestInvitation.InvitationStatus.REVOKED);
        invitationRepository.save(invitation);
    }
    
    @Transactional
    public void expireOldInvitations() {
        List<TestInvitation> expiredInvitations = invitationRepository
            .findByInvitationStatusAndExpiresAtBefore(
                TestInvitation.InvitationStatus.SENT, 
                LocalDateTime.now()
            );
        
        expiredInvitations.forEach(inv -> 
            inv.setInvitationStatus(TestInvitation.InvitationStatus.EXPIRED)
        );
        
        invitationRepository.saveAll(expiredInvitations);
        log.info("Expired {} invitations", expiredInvitations.size());
    }
    
    private TestInvitationResponse mapToResponse(TestInvitation invitation, Exam exam) {
        return TestInvitationResponse.builder()
            .invitationId(invitation.getInvitationId())
            .examId(exam.getExamId())
            .examTitle(exam.getExamName())
            .candidateEmail(invitation.getCandidateEmail())
            .candidateName(invitation.getCandidateName())
            .accessToken(invitation.getAccessToken())
            .invitationStatus(invitation.getInvitationStatus().name())
            .sentAt(invitation.getSentAt())
            .expiresAt(invitation.getExpiresAt())
            .testLink("/exam/access/" + invitation.getAccessToken())
            .build();
    }
}
