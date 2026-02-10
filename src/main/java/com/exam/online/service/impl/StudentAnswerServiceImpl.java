package com.exam.online.service.impl;

import com.exam.online.dto.StudentAnswerDTO;
import com.exam.online.entity.StudentAnswer;
import com.exam.online.repository.StudentAnswerRepository;
import com.exam.online.service.StudentAnswerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

/**
 * StudentAnswerServiceImpl - Implementation of StudentAnswerService
 * Manages student answers and answer evaluation
 */
@Service
@Transactional
public class StudentAnswerServiceImpl implements StudentAnswerService {

    @Autowired
    private StudentAnswerRepository studentAnswerRepository;

    @Override
    public StudentAnswerDTO saveAnswer(StudentAnswerDTO answerDTO) {
        StudentAnswer answer = StudentAnswer.builder()
                .examSessionId(answerDTO.getExamSessionId())
                .selectedAnswer(answerDTO.getSelectedAnswer())
                .timeSpentSeconds(answerDTO.getTimeSpentSeconds())
                .build();

        StudentAnswer savedAnswer = studentAnswerRepository.save(answer);
        return mapToDTO(savedAnswer);
    }

    @Override
    public StudentAnswerDTO getAnswerById(Integer answerId) {
        StudentAnswer answer = studentAnswerRepository.findById(answerId)
                .orElseThrow(() -> new RuntimeException("Answer not found"));
        return mapToDTO(answer);
    }

    @Override
    public List<StudentAnswerDTO> getAnswersByStudent(Integer studentId) {
        return studentAnswerRepository.findByStudentUserId(studentId)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<StudentAnswerDTO> getAnswersByExam(Integer examId) {
        return studentAnswerRepository.findByQuestionExamExamId(examId)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<StudentAnswerDTO> getAnswersBySession(Integer sessionId) {
        return studentAnswerRepository.findByExamSessionId(sessionId)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public Boolean checkAnswer(String studentAnswer, String correctAnswer) {
        if (studentAnswer == null || correctAnswer == null) {
            return false;
        }
        return studentAnswer.trim().equalsIgnoreCase(correctAnswer.trim());
    }

    @Override
    public Integer calculateMarksForAnswer(String studentAnswer, String correctAnswer, Integer marks) {
        if (checkAnswer(studentAnswer, correctAnswer)) {
            return marks;
        }
        return 0;
    }

    private StudentAnswerDTO mapToDTO(StudentAnswer answer) {
        return StudentAnswerDTO.builder()
                .answerId(answer.getAnswerId())
                .questionId(answer.getQuestion().getQuestionId())
                .studentId(answer.getStudent().getUserId())
                .selectedAnswer(answer.getSelectedAnswer())
                .isCorrect(answer.getIsCorrect())
                .marksObtained(answer.getMarksObtained())
                .timeSpentSeconds(answer.getTimeSpentSeconds())
                .build();
    }
}
