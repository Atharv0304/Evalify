package com.exam.online.repository;

import com.exam.online.entity.PracticeSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.List;

@Repository
public interface PracticeSessionRepository extends JpaRepository<PracticeSession, Integer> {
    Optional<PracticeSession> findBySessionUuid(String sessionUuid);
    List<PracticeSession> findByStudentUserId(Integer studentId);
    List<PracticeSession> findByStudentUserIdAndStatus(Integer studentId, PracticeSession.SessionStatus status);
}
