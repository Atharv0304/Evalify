package com.exam.online.service;

import com.exam.online.dto.ResultDTO;
import java.util.List;

/**
 * ExamService - Handles exam evaluation and result management
 * Calculates scores, determines pass/fail, and stores results
 */
public interface ResultService {
    ResultDTO submitExam(Integer examId, Integer studentId);
    ResultDTO getResultByExamAndStudent(Integer examId, Integer studentId);
    List<ResultDTO> getResultsByStudent(Integer studentId);
    List<ResultDTO> getResultsByExam(Integer examId);
    void evaluateExam(Integer examId, Integer studentId);
    Double calculatePercentage(Integer obtainedMarks, Integer totalMarks);
    String determineStatus(Double percentage, Integer passingPercentage);
}
