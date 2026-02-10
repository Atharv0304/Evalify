package com.exam.online.repository;

import com.exam.online.entity.StudentAnswer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 * StudentAnswerRepository - JPA Repository for StudentAnswer entity
 * Provides CRUD operations and custom queries for student answers
 */
@Repository
public interface StudentAnswerRepository extends JpaRepository<StudentAnswer, Integer> {
    List<StudentAnswer> findByStudentUserId(Integer studentId);
    List<StudentAnswer> findByQuestionExamExamId(Integer examId);
    List<StudentAnswer> findByExamSessionId(Integer examSessionId);
    List<StudentAnswer> findByStudentUserIdAndQuestionExamExamId(Integer studentId, Integer examId);

    @Query("SELECT sa FROM StudentAnswer sa WHERE sa.examSessionId = :sessionId AND sa.question.questionId = :questionId")
    List<StudentAnswer> findBySessionIdAndQuestionId(@Param("sessionId") Integer sessionId, @Param("questionId") Integer questionId);

    @Query("SELECT COUNT(sa) FROM StudentAnswer sa WHERE sa.student.userId = :studentId AND sa.question.exam.examId = :examId AND sa.isCorrect = true")
    Integer countCorrectAnswers(@Param("studentId") Integer studentId, @Param("examId") Integer examId);
}
