package com.exam.online.repository;

import com.exam.online.entity.StudentInvitation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentInvitationRepository extends JpaRepository<StudentInvitation, Integer> {
    
    List<StudentInvitation> findByExamExamId(Integer examId);
    
    List<StudentInvitation> findByStudentEmail(String studentEmail);
    
    Optional<StudentInvitation> findByExamExamIdAndStudentEmail(Integer examId, String studentEmail);
    
    boolean existsByExamExamIdAndStudentEmail(Integer examId, String studentEmail);
    
    List<StudentInvitation> findByStatusAndExamExamId(StudentInvitation.InvitationStatus status, Integer examId);
    
    @Query("SELECT COUNT(si) FROM StudentInvitation si WHERE si.exam.examId = :examId AND si.status = 'PENDING'")
    long countPendingInvitations(Integer examId);
    
    @Query("SELECT COUNT(si) FROM StudentInvitation si WHERE si.exam.examId = :examId AND si.status = 'ACCEPTED'")
    long countAcceptedInvitations(Integer examId);
}
