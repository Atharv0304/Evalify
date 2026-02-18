package com.exam.online.repository;

import com.exam.online.entity.ProgrammingQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ProgrammingQuestionRepository extends JpaRepository<ProgrammingQuestion, Integer> {
    List<ProgrammingQuestion> findByTestExamId(Integer testId);
    List<ProgrammingQuestion> findByLanguageAndIsActiveTrue(String language);
    List<ProgrammingQuestion> findByLanguageAndTopicAndIsActiveTrue(String language, String topic);
    List<ProgrammingQuestion> findByLanguageAndDifficultyAndIsActiveTrue(String language, ProgrammingQuestion.Difficulty difficulty);
    List<ProgrammingQuestion> findByQuestionTypeAndIsActiveTrue(ProgrammingQuestion.QuestionType questionType);
    long countByTestExamId(Integer testId);
}
