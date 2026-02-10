package com.exam.online.repository;

import com.exam.online.entity.ExamSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.List;

/**
 * ExamSessionRepository - JPA Repository for ExamSession entity
 * Provides CRUD operations and custom queries for exam sessions
 */
@Repository
public interface ExamSessionRepository extends JpaRepository<ExamSession, Integer> {
    Optional<ExamSession> findByExamExamIdAndStudentUserId(Integer examId, Integer studentId);
    List<ExamSession> findByStudentUserId(Integer studentId);
    List<ExamSession> findByExamExamId(Integer examId);
    Optional<ExamSession> findBySessionId(Integer sessionId);
}
