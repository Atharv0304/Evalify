package com.exam.online.service.impl;

import com.exam.online.dto.QuestionDTO;
import com.exam.online.entity.Exam;
import com.exam.online.entity.Question;
import com.exam.online.repository.ExamRepository;
import com.exam.online.repository.QuestionRepository;
import com.exam.online.service.QuestionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

/**
 * QuestionServiceImpl - Implementation of QuestionService
 * Manages question operations
 */
@Service
@Transactional
public class QuestionServiceImpl implements QuestionService {

    @Autowired
    private QuestionRepository questionRepository;

    @Autowired
    private ExamRepository examRepository;

    @Override
    public QuestionDTO createQuestion(Integer examId, QuestionDTO questionDTO) {
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new RuntimeException("Exam not found"));

        Question question = Question.builder()
                .exam(exam)
                .questionText(questionDTO.getQuestionText())
                .questionType(Question.QuestionType.valueOf(questionDTO.getQuestionType()))
                .optionA(questionDTO.getOptionA())
                .optionB(questionDTO.getOptionB())
                .optionC(questionDTO.getOptionC())
                .optionD(questionDTO.getOptionD())
                .correctAnswer(questionDTO.getCorrectAnswer())
                .marks(questionDTO.getMarks())
                .difficultyLevel(Question.DifficultyLevel.valueOf(questionDTO.getDifficultyLevel()))
                .isActive(true)
                .build();

        Question savedQuestion = questionRepository.save(question);
        return mapToDTO(savedQuestion);
    }

    @Override
    public QuestionDTO updateQuestion(Integer questionId, QuestionDTO questionDTO) {
        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new RuntimeException("Question not found"));

        if (questionDTO.getQuestionText() != null) question.setQuestionText(questionDTO.getQuestionText());
        if (questionDTO.getOptionA() != null) question.setOptionA(questionDTO.getOptionA());
        if (questionDTO.getOptionB() != null) question.setOptionB(questionDTO.getOptionB());
        if (questionDTO.getOptionC() != null) question.setOptionC(questionDTO.getOptionC());
        if (questionDTO.getOptionD() != null) question.setOptionD(questionDTO.getOptionD());
        if (questionDTO.getCorrectAnswer() != null) question.setCorrectAnswer(questionDTO.getCorrectAnswer());
        if (questionDTO.getMarks() != null) question.setMarks(questionDTO.getMarks());

        Question updatedQuestion = questionRepository.save(question);
        return mapToDTO(updatedQuestion);
    }

    @Override
    public void deleteQuestion(Integer questionId) {
        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new RuntimeException("Question not found"));
        question.setIsActive(false);
        questionRepository.save(question);
    }

    @Override
    public QuestionDTO getQuestionById(Integer questionId) {
        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new RuntimeException("Question not found"));
        return mapToDTO(question);
    }

    @Override
    public List<QuestionDTO> getQuestionsByExam(Integer examId) {
        return questionRepository.findByExamExamIdAndIsActive(examId, true)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public Integer getQuestionCountByExam(Integer examId) {
        return questionRepository.countByExamExamIdAndIsActive(examId, true);
    }

    @Override
    public void updateQuestionNumber(Integer examId) {
        List<Question> questions = questionRepository.findByExamExamIdAndIsActive(examId, true);
        for (int i = 0; i < questions.size(); i++) {
            questions.get(i).setQuestionNumber(i + 1);
            questionRepository.save(questions.get(i));
        }
    }

    @Override
    public List<QuestionDTO> getAllQuestionsForExam(Integer examId) {
        return questionRepository.findByExamExamId(examId)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    private QuestionDTO mapToDTO(Question question) {
        return QuestionDTO.builder()
                .questionId(question.getQuestionId())
                .examId(question.getExam().getExamId())
                .questionText(question.getQuestionText())
                .questionType(question.getQuestionType().toString())
                .optionA(question.getOptionA())
                .optionB(question.getOptionB())
                .optionC(question.getOptionC())
                .optionD(question.getOptionD())
                .correctAnswer(question.getCorrectAnswer())
                .marks(question.getMarks())
                .difficultyLevel(question.getDifficultyLevel().toString())
                .questionNumber(question.getQuestionNumber())
                .isActive(question.getIsActive())
                .build();
    }
}
