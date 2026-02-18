package com.exam.online.service;

import com.exam.online.dto.ExamDTO;
import com.exam.online.dto.QuestionDTO;
import com.exam.online.entity.Exam;
import java.util.List;

/**
 * ExamService - Handles exam-related business logic
 * Manages exam creation, updates, publication, and retrieval
 */
public interface ExamService {
    ExamDTO createExam(ExamDTO examDTO);
    ExamDTO updateExam(Integer examId, ExamDTO examDTO);
    void deleteExam(Integer examId);
    ExamDTO getExamById(Integer examId);
    List<ExamDTO> getAllExams();
    List<ExamDTO> getPublishedExams();
    List<ExamDTO> getExamsByAdmin(Integer adminId);
    void publishExam(Integer examId);
    void unpublishExam(Integer examId);
    List<ExamDTO> getAvailableExamsForStudent();
    List<ExamDTO> searchExamsBySubject(String subject);
    
    // Test Creator specific methods
    ExamDTO createExamByCreator(ExamDTO examDTO, String creatorUsername);
    List<ExamDTO> getExamsByCreator(String creatorUsername);
    ExamDTO updateExamByCreator(Integer examId, ExamDTO examDTO, String creatorUsername);
    ExamDTO publishExamByCreator(Integer examId, String creatorUsername);
    QuestionDTO createQuestionByCreator(Integer examId, QuestionDTO questionDTO, String creatorUsername);
    List<QuestionDTO> getQuestionsByExam(Integer examId);
    
    // Student specific methods
    List<?> getStudentResults(String studentEmail);
    Object getStudentExamResult(String studentEmail, Integer examId);
    
    // Question Bank methods
    ExamDTO createExamFromQuestionBank(com.exam.online.dto.CreateExamWithQuestionsDTO dto, Integer creatorId);
}
