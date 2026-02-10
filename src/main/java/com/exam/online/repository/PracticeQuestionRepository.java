package com.exam.online.repository;

import com.exam.online.entity.PracticeQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PracticeQuestionRepository extends JpaRepository<PracticeQuestion, Long> {
    
    @Query(value = "SELECT * FROM practice_questions WHERE language = :language " +
            "AND topic IN (:topics) AND difficulty = :difficulty AND is_active = true " +
            "ORDER BY RAND() LIMIT :limit", nativeQuery = true)
    List<PracticeQuestion> findRandomQuestions(
            @Param("language") String language,
            @Param("topics") List<String> topics,
            @Param("difficulty") String difficulty,
            @Param("limit") int limit
    );
    
    @Query(value = "SELECT * FROM practice_questions WHERE language = :language " +
            "AND difficulty = :difficulty AND is_active = true " +
            "ORDER BY RAND() LIMIT :limit", nativeQuery = true)
    List<PracticeQuestion> findRandomQuestionsByLanguageAndDifficulty(
            @Param("language") String language,
            @Param("difficulty") String difficulty,
            @Param("limit") int limit
    );
    
    List<PracticeQuestion> findByLanguageAndIsActiveTrue(String language);
    
    @Query("SELECT DISTINCT p.topic FROM PracticeQuestion p WHERE p.language = :language AND p.isActive = true")
    List<String> findTopicsByLanguage(@Param("language") String language);
}
