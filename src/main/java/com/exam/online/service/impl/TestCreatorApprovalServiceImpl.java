package com.exam.online.service.impl;

import com.exam.online.dto.TestCreatorApprovalDTO;
import com.exam.online.dto.ApprovalDecisionRequest;
import com.exam.online.entity.TestCreatorApproval;
import com.exam.online.entity.User;
import com.exam.online.exception.ResourceNotFoundException;
import com.exam.online.repository.TestCreatorApprovalRepository;
import com.exam.online.repository.UserRepository;
import com.exam.online.service.TestCreatorApprovalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class TestCreatorApprovalServiceImpl implements TestCreatorApprovalService {
    
    @Autowired
    private TestCreatorApprovalRepository approvalRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Override
    public List<TestCreatorApprovalDTO> getPendingApprovals() {
        return approvalRepository.findByStatusOrderByCreatedAtDesc(TestCreatorApproval.ApprovalStatus.PENDING)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }
    
    @Override
    public TestCreatorApprovalDTO getApprovalStatus(Integer creatorId) {
        TestCreatorApproval approval = approvalRepository.findByCreatorUserId(creatorId)
                .orElseThrow(() -> new ResourceNotFoundException("Approval request not found for creator: " + creatorId));
        return mapToDTO(approval);
    }
    
    @Override
    public TestCreatorApprovalDTO approveTestCreator(Integer creatorId, Integer adminId) {
        TestCreatorApproval approval = approvalRepository.findByCreatorUserId(creatorId)
                .orElseThrow(() -> new ResourceNotFoundException("Approval request not found"));
        
        User admin = userRepository.findById(adminId)
                .orElseThrow(() -> new ResourceNotFoundException("Admin user not found"));
        
        approval.setStatus(TestCreatorApproval.ApprovalStatus.APPROVED);
        approval.setApprovedBy(admin);
        approval.setApprovalDate(LocalDateTime.now());
        
        TestCreatorApproval updated = approvalRepository.save(approval);
        return mapToDTO(updated);
    }
    
    @Override
    public TestCreatorApprovalDTO rejectTestCreator(ApprovalDecisionRequest request, Integer adminId) {
        TestCreatorApproval approval = approvalRepository.findByCreatorUserId(request.getCreatorId())
                .orElseThrow(() -> new ResourceNotFoundException("Approval request not found"));
        
        User admin = userRepository.findById(adminId)
                .orElseThrow(() -> new ResourceNotFoundException("Admin user not found"));
        
        approval.setStatus(TestCreatorApproval.ApprovalStatus.REJECTED);
        approval.setApprovedBy(admin);
        approval.setApprovalDate(LocalDateTime.now());
        approval.setRejectionReason(request.getRejectionReason());
        
        TestCreatorApproval updated = approvalRepository.save(approval);
        return mapToDTO(updated);
    }
    
    @Override
    public void createApprovalRequest(Integer creatorId) {
        User creator = userRepository.findById(creatorId)
                .orElseThrow(() -> new ResourceNotFoundException("Creator user not found"));
        
        TestCreatorApproval approval = TestCreatorApproval.builder()
                .creator(creator)
                .status(TestCreatorApproval.ApprovalStatus.PENDING)
                .build();
        
        approvalRepository.save(approval);
    }
    
    @Override
    public boolean isCreatorApproved(Integer creatorId) {
        return approvalRepository.findByCreatorUserId(creatorId)
                .map(approval -> approval.getStatus() == TestCreatorApproval.ApprovalStatus.APPROVED)
                .orElse(false);
    }
    
    @Override
    public List<TestCreatorApprovalDTO> getAllApprovals() {
        return approvalRepository.findAll()
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }
    
    private TestCreatorApprovalDTO mapToDTO(TestCreatorApproval approval) {
        return TestCreatorApprovalDTO.builder()
                .approvalId(approval.getApprovalId())
                .creatorId(approval.getCreator().getUserId())
                .creatorUsername(approval.getCreator().getUsername())
                .creatorEmail(approval.getCreator().getEmail())
                .creatorName(approval.getCreator().getFirstName() + " " + approval.getCreator().getLastName())
                .status(approval.getStatus())
                .approvedByUsername(approval.getApprovedBy() != null ? approval.getApprovedBy().getUsername() : null)
                .approvalDate(approval.getApprovalDate())
                .rejectionReason(approval.getRejectionReason())
                .createdAt(approval.getCreatedAt())
                .build();
    }
}
