package com.exam.online.repository;

import com.exam.online.entity.Result;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.List;

/**
 * ResultRepository - JPA Repository for Result entity
 * Provides CRUD operations and custom queries for exam results
 */
@Repository
public interface ResultRepository extends JpaRepository<Result, Integer> {
    Optional<Result> findByExamExamIdAndStudentUserId(Integer examId, Integer studentId);
    List<Result> findByStudentUserId(Integer studentId);
    List<Result> findByExamExamId(Integer examId);
    List<Result> findByStudentUserIdAndStatus(Integer studentId, Result.ResultStatus status);

    @Query("SELECT r FROM Result r WHERE r.exam.examId = :examId")
    List<Result> findResultsByExam(@Param("examId") Integer examId);

    @Query("SELECT COUNT(r) FROM Result r WHERE r.exam.examId = :examId AND r.status = 'PASS'")
    Integer countPassedStudents(@Param("examId") Integer examId);

    @Query("SELECT AVG(r.percentage) FROM Result r WHERE r.exam.examId = :examId")
    Double getAveragePercentage(@Param("examId") Integer examId);

    long countByStudentUserId(Integer studentId);
    List<Result> findTop5ByStudentUserIdOrderBySubmittedAtDesc(Integer studentId);
}
