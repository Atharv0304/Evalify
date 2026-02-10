package com.exam.online.service;

import com.exam.online.dto.QuestionDTO;
import java.util.List;

/**
 * QuestionService - Handles question-related business logic
 * Manages question creation, updates, and retrieval
 */
public interface QuestionService {
    QuestionDTO createQuestion(Integer examId, QuestionDTO questionDTO);
    QuestionDTO updateQuestion(Integer questionId, QuestionDTO questionDTO);
    void deleteQuestion(Integer questionId);
    QuestionDTO getQuestionById(Integer questionId);
    List<QuestionDTO> getQuestionsByExam(Integer examId);
    Integer getQuestionCountByExam(Integer examId);
    void updateQuestionNumber(Integer examId);
    List<QuestionDTO> getAllQuestionsForExam(Integer examId);
}
