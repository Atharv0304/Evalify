package com.exam.online.repository;

import com.exam.online.entity.Exam;
import com.exam.online.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 * ExamRepository - JPA Repository for Exam entity
 * Provides CRUD operations and custom queries for exams
 */
@Repository
public interface ExamRepository extends JpaRepository<Exam, Integer> {
    List<Exam> findByIsPublishedAndIsActive(Boolean isPublished, Boolean isActive);
    List<Exam> findByIsPublishedTrue();
    List<Exam> findByCreatedByUserId(Integer userId);
    List<Exam> findByCreatedBy(User user);
    List<Exam> findBySubject(String subject);
    List<Exam> findByIsActive(Boolean isActive);

    @Query("SELECT e FROM Exam e WHERE e.isPublished = true AND e.isActive = true")
    List<Exam> findAllActivePublishedExams();

    @Query("SELECT e FROM Exam e WHERE e.createdBy.userId = :createdById AND e.isActive = true")
    List<Exam> findExamsByAdmin(@Param("createdById") Integer createdById);
}
