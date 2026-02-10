package com.exam.online.service;

import com.exam.online.entity.Exam;
import com.exam.online.entity.StudentInvitation;
import com.exam.online.entity.User;
import com.exam.online.repository.ExamRepository;
import com.exam.online.repository.StudentInvitationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TestAccessService {
    
    @Autowired
    private ExamRepository examRepository;
    
    @Autowired
    private StudentInvitationRepository invitationRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    public boolean canStudentAccessTest(Integer examId, User student, String testPassword) {
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new RuntimeException("Exam not found"));
        
        // Check if test is published
        if (!exam.getIsPublished()) {
            throw new RuntimeException("Test is not published");
        }
        
        // Practice mode - anyone can access
        if (exam.getIsPracticeMode()) {
            return true;
        }
        
        // Check test password if set
        if (exam.getTestPassword() != null && !exam.getTestPassword().isEmpty()) {
            if (testPassword == null || !passwordEncoder.matches(testPassword, exam.getTestPassword())) {
                throw new RuntimeException("Invalid test password");
            }
        }
        
        // Check whitelist if required
        if (exam.getRequiresWhitelist()) {
            boolean isWhitelisted = invitationRepository.existsByExamExamIdAndStudentEmail(examId, student.getEmail());
            if (!isWhitelisted) {
                throw new RuntimeException("You are not authorized to take this test. Contact the test creator.");
            }
        }
        
        return true;
    }
    
    public List<Exam> getAccessibleTestsForStudent(User student) {
        // Get all published tests
        List<Exam> allTests = examRepository.findByIsPublishedTrue();
        
        // Filter based on access rules
        return allTests.stream()
                .filter(exam -> {
                    // Practice mode tests are always accessible
                    if (exam.getIsPracticeMode()) {
                        return true;
                    }
                    
                    // If whitelist required, check invitation
                    if (exam.getRequiresWhitelist()) {
                        return invitationRepository.existsByExamExamIdAndStudentEmail(
                                exam.getExamId(), student.getEmail());
                    }
                    
                    // If no whitelist and no password, accessible
                    // If password required, will be checked at test start
                    return true;
                })
                .toList();
    }
}
