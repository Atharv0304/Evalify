package com.exam.online.repository;

import com.exam.online.entity.TestInvitation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TestInvitationRepository extends JpaRepository<TestInvitation, Integer> {
    
    Optional<TestInvitation> findByAccessToken(String accessToken);
    
    List<TestInvitation> findByExam_ExamId(Integer examId);
    
    List<TestInvitation> findByCandidateEmail(String email);
    
    Optional<TestInvitation> findByExam_ExamIdAndCandidateEmail(Integer examId, String email);
    
    List<TestInvitation> findByInvitationStatusAndExpiresAtBefore(
        TestInvitation.InvitationStatus status, 
        LocalDateTime dateTime
    );
    
    boolean existsByExam_ExamIdAndCandidateEmail(Integer examId, String email);
}
