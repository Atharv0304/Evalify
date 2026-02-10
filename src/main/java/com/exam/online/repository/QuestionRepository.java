package com.exam.online.repository;

import com.exam.online.entity.Question;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 * QuestionRepository - JPA Repository for Question entity
 * Provides CRUD operations and custom queries for questions
 */
@Repository
public interface QuestionRepository extends JpaRepository<Question, Integer> {
    List<Question> findByExamExamId(Integer examId);
    List<Question> findByExamExamIdAndIsActive(Integer examId, Boolean isActive);
    Integer countByExamExamId(Integer examId);
    Integer countByExamExamIdAndIsActive(Integer examId, Boolean isActive);
}
