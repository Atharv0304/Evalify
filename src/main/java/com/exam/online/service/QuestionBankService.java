package com.exam.online.service;

import com.exam.online.dto.QuestionBankDTO;
import com.exam.online.entity.QuestionBank.QuestionType;
import com.exam.online.entity.QuestionBank.DifficultyLevel;

import java.util.List;

public interface QuestionBankService {
    List<QuestionBankDTO> getAllQuestions();
    List<QuestionBankDTO> getQuestionsByType(QuestionType type);
    List<QuestionBankDTO> getQuestionsByDifficulty(DifficultyLevel difficulty);
    List<QuestionBankDTO> getQuestionsByTopic(String topic);
    List<QuestionBankDTO> getQuestionsByLanguage(String language);
    List<String> getAllTopics();
    List<String> getAllLanguages();
    List<QuestionBankDTO> getRandomQuestions(int count);
    List<QuestionBankDTO> getRandomQuestionsByType(QuestionType type, int count);
    QuestionBankDTO createQuestion(QuestionBankDTO dto);
}
