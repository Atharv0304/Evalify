package com.exam.online.service.impl;

import com.exam.online.dto.ResultDTO;
import com.exam.online.entity.Exam;
import com.exam.online.entity.Result;
import com.exam.online.entity.StudentAnswer;
import com.exam.online.entity.User;
import com.exam.online.repository.ExamRepository;
import com.exam.online.repository.ResultRepository;
import com.exam.online.repository.StudentAnswerRepository;
import com.exam.online.repository.UserRepository;
import com.exam.online.service.ResultService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/**
 * ResultServiceImpl - Implementation of ResultService
 * Handles exam evaluation and result management
 */
@Service
@Transactional
public class ResultServiceImpl implements ResultService {

    @Autowired
    private ResultRepository resultRepository;

    @Autowired
    private StudentAnswerRepository studentAnswerRepository;

    @Autowired
    private ExamRepository examRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    public ResultDTO submitExam(Integer examId, Integer studentId) {
        evaluateExam(examId, studentId);
        return getResultByExamAndStudent(examId, studentId);
    }

    @Override
    public ResultDTO getResultByExamAndStudent(Integer examId, Integer studentId) {
        Result result = resultRepository.findByExamExamIdAndStudentUserId(examId, studentId)
                .orElseThrow(() -> new RuntimeException("Result not found"));
        return mapToDTO(result);
    }

    @Override
    public List<ResultDTO> getResultsByStudent(Integer studentId) {
        return resultRepository.findByStudentUserId(studentId)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<ResultDTO> getResultsByExam(Integer examId) {
        return resultRepository.findByExamExamId(examId)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public void evaluateExam(Integer examId, Integer studentId) {
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new RuntimeException("Exam not found"));

        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        // Get all student answers
        List<StudentAnswer> answers = studentAnswerRepository.findByStudentUserIdAndQuestionExamExamId(studentId, examId);

        int correctAnswers = 0;
        int totalMarks = 0;
        int obtainedMarks = 0;

        for (StudentAnswer answer : answers) {
            int questionMarks = answer.getQuestion().getMarks();
            totalMarks += questionMarks;

            if (answer.getSelectedAnswer() != null &&
                    answer.getSelectedAnswer().trim().equalsIgnoreCase(answer.getQuestion().getCorrectAnswer().trim())) {
                correctAnswers++;
                answer.setIsCorrect(true);
                answer.setMarksObtained(questionMarks);
                obtainedMarks += questionMarks;
            } else {
                answer.setIsCorrect(false);
                answer.setMarksObtained(0);
            }
            studentAnswerRepository.save(answer);
        }

        // Create or update result
        Result result = resultRepository.findByExamExamIdAndStudentUserId(examId, studentId)
                .orElse(null);

        if (result == null) {
            result = new Result();
            result.setExam(exam);
            result.setStudent(student);
        }

        result.setTotalMarks(exam.getTotalMarks());
        result.setObtainedMarks(obtainedMarks);
        result.setTotalQuestions(answers.size());
        result.setCorrectAnswers(correctAnswers);
        result.setWrongAnswers(answers.size() - correctAnswers);

        Double percentage = calculatePercentage(obtainedMarks, exam.getTotalMarks());
        result.setPercentage(BigDecimal.valueOf(percentage));

        String status = determineStatus(percentage, exam.getPassingPercentage());
        result.setStatus(Result.ResultStatus.valueOf(status));

        resultRepository.save(result);
    }

    @Override
    public Double calculatePercentage(Integer obtainedMarks, Integer totalMarks) {
        if (totalMarks == 0) return 0.0;
        return (double) (obtainedMarks * 100) / totalMarks;
    }

    @Override
    public String determineStatus(Double percentage, Integer passingPercentage) {
        if (percentage >= passingPercentage) {
            return "PASS";
        }
        return "FAIL";
    }

    private ResultDTO mapToDTO(Result result) {
        return ResultDTO.builder()
                .resultId(result.getResultId())
                .examId(result.getExam().getExamId())
                .examName(result.getExam().getExamName())
                .studentId(result.getStudent().getUserId())
                .studentName(result.getStudent().getFullName())
                .totalMarks(result.getTotalMarks())
                .obtainedMarks(result.getObtainedMarks())
                .percentage(result.getPercentage().doubleValue())
                .status(result.getStatus().toString())
                .totalQuestions(result.getTotalQuestions())
                .correctAnswers(result.getCorrectAnswers())
                .wrongAnswers(result.getWrongAnswers())
                .attempts(result.getAttempts())
                .submittedAt(result.getSubmittedAt())
                .build();
    }
}
