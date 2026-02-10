package com.exam.online.service.impl;

import com.exam.online.dto.StudentInvitationDTO;
import com.exam.online.entity.StudentInvitation;
import com.exam.online.entity.Exam;
import com.exam.online.entity.User;
import com.exam.online.exception.ResourceNotFoundException;
import com.exam.online.exception.BadRequestException;
import com.exam.online.repository.StudentInvitationRepository;
import com.exam.online.repository.ExamRepository;
import com.exam.online.repository.UserRepository;
import com.exam.online.service.StudentInvitationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class StudentInvitationServiceImpl implements StudentInvitationService {
    
    @Autowired
    private StudentInvitationRepository invitationRepository;
    
    @Autowired
    private ExamRepository examRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Override
    public StudentInvitationDTO sendInvitation(Integer examId, String studentEmail, String testPassword, Integer creatorId) {
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new ResourceNotFoundException("Exam not found"));
        
        User creator = userRepository.findById(creatorId)
                .orElseThrow(() -> new ResourceNotFoundException("Creator not found"));
        
        // Check if invitation already exists
        if (invitationRepository.findByExamExamIdAndStudentEmail(examId, studentEmail).isPresent()) {
            throw new BadRequestException("Invitation already sent to this student for this exam");
        }
        
        StudentInvitation invitation = StudentInvitation.builder()
                .exam(exam)
                .studentEmail(studentEmail)
                .testPassword(testPassword)
                .status(StudentInvitation.InvitationStatus.PENDING)
                .invitedBy(creator)
                .build();
        
        StudentInvitation saved = invitationRepository.save(invitation);
        return mapToDTO(saved);
    }
    
    @Override
    public List<StudentInvitationDTO> getExamInvitations(Integer examId) {
        return invitationRepository.findByExamExamId(examId)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<StudentInvitationDTO> getStudentInvitations(String studentEmail) {
        return invitationRepository.findByStudentEmail(studentEmail)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }
    
    @Override
    public StudentInvitationDTO acceptInvitation(Integer examId, String studentEmail) {
        StudentInvitation invitation = invitationRepository.findByExamExamIdAndStudentEmail(examId, studentEmail)
                .orElseThrow(() -> new ResourceNotFoundException("No invitation found for this exam and email"));
        
        if (invitation.getStatus() != StudentInvitation.InvitationStatus.PENDING) {
            throw new BadRequestException("Invitation is already " + invitation.getStatus());
        }
        
        invitation.setStatus(StudentInvitation.InvitationStatus.ACCEPTED);
        invitation.setAcceptedAt(LocalDateTime.now());
        
        StudentInvitation updated = invitationRepository.save(invitation);
        return mapToDTO(updated);
    }
    
    @Override
    public boolean verifyTestPassword(Integer examId, String studentEmail, String testPassword) {
        StudentInvitation invitation = invitationRepository.findByExamExamIdAndStudentEmail(examId, studentEmail)
                .orElseThrow(() -> new ResourceNotFoundException("No invitation found"));
        
        return invitation.getTestPassword().equals(testPassword);
    }
    
    @Override
    public StudentInvitationDTO getInvitation(Integer invitationId) {
        StudentInvitation invitation = invitationRepository.findById(invitationId)
                .orElseThrow(() -> new ResourceNotFoundException("Invitation not found"));
        return mapToDTO(invitation);
    }
    
    @Override
    public void revokeInvitation(Integer invitationId) {
        StudentInvitation invitation = invitationRepository.findById(invitationId)
                .orElseThrow(() -> new ResourceNotFoundException("Invitation not found"));
        
        invitationRepository.deleteById(invitationId);
    }
    
    @Override
    public long getAcceptedInvitationsCount(Integer examId) {
        return invitationRepository.countAcceptedInvitations(examId);
    }
    
    private StudentInvitationDTO mapToDTO(StudentInvitation invitation) {
        return StudentInvitationDTO.builder()
                .invitationId(invitation.getInvitationId())
                .examId(invitation.getExam().getExamId())
                .examName(invitation.getExam().getExamName())
                .studentEmail(invitation.getStudentEmail())
                .testPassword(invitation.getTestPassword())
                .status(invitation.getStatus())
                .invitedById(invitation.getInvitedBy().getUserId())
                .invitedByUsername(invitation.getInvitedBy().getUsername())
                .acceptedAt(invitation.getAcceptedAt())
                .createdAt(invitation.getCreatedAt())
                .build();
    }
}
