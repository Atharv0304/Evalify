package com.exam.online.repository;

import com.exam.online.entity.QuestionBank;
import com.exam.online.entity.QuestionBank.QuestionType;
import com.exam.online.entity.QuestionBank.DifficultyLevel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuestionBankRepository extends JpaRepository<QuestionBank, Integer> {
    
    List<QuestionBank> findByIsActive(Boolean isActive);
    
    List<QuestionBank> findByQuestionTypeAndIsActive(QuestionType questionType, Boolean isActive);
    
    List<QuestionBank> findByDifficultyLevelAndIsActive(DifficultyLevel difficultyLevel, Boolean isActive);
    
    List<QuestionBank> findByTopicAndIsActive(String topic, Boolean isActive);
    
    List<QuestionBank> findByLanguageAndIsActive(String language, Boolean isActive);
    
    @Query("SELECT DISTINCT q.topic FROM QuestionBank q WHERE q.isActive = true")
    List<String> findAllTopics();
    
    @Query("SELECT DISTINCT q.language FROM QuestionBank q WHERE q.isActive = true")
    List<String> findAllLanguages();
    
    @Query(value = "SELECT * FROM question_bank WHERE is_active = true AND language = :language ORDER BY RAND() LIMIT :limit", nativeQuery = true)
    List<QuestionBank> findRandomByLanguage(@Param("language") String language, @Param("limit") int limit);
    
    @Query(value = "SELECT * FROM question_bank WHERE is_active = true AND question_type = :questionType ORDER BY RAND() LIMIT :limit", nativeQuery = true)
    List<QuestionBank> findRandomByType(@Param("questionType") String questionType, @Param("limit") int limit);
    
    @Query(value = "SELECT * FROM question_bank WHERE is_active = true ORDER BY RAND() LIMIT :limit", nativeQuery = true)
    List<QuestionBank> findRandomQuestions(@Param("limit") int limit);
}
