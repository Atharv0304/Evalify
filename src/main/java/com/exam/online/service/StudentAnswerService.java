package com.exam.online.service;

import com.exam.online.dto.StudentAnswerDTO;
import java.util.List;

/**
 * StudentAnswerService - Handles student answer submission and evaluation
 * Stores answers and checks correctness
 */
public interface StudentAnswerService {
    StudentAnswerDTO saveAnswer(StudentAnswerDTO answerDTO);
    StudentAnswerDTO getAnswerById(Integer answerId);
    List<StudentAnswerDTO> getAnswersByStudent(Integer studentId);
    List<StudentAnswerDTO> getAnswersByExam(Integer examId);
    List<StudentAnswerDTO> getAnswersBySession(Integer sessionId);
    Boolean checkAnswer(String studentAnswer, String correctAnswer);
    Integer calculateMarksForAnswer(String studentAnswer, String correctAnswer, Integer marks);
}
