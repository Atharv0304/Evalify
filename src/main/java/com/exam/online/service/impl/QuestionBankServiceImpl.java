package com.exam.online.service.impl;

import com.exam.online.dto.QuestionBankDTO;
import com.exam.online.entity.QuestionBank;
import com.exam.online.entity.QuestionBank.QuestionType;
import com.exam.online.entity.QuestionBank.DifficultyLevel;
import com.exam.online.repository.QuestionBankRepository;
import com.exam.online.service.QuestionBankService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class QuestionBankServiceImpl implements QuestionBankService {

    @Autowired
    private QuestionBankRepository questionBankRepository;

    @Override
    public List<QuestionBankDTO> getAllQuestions() {
        return questionBankRepository.findByIsActive(true)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<QuestionBankDTO> getQuestionsByType(QuestionType type) {
        return questionBankRepository.findByQuestionTypeAndIsActive(type, true)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<QuestionBankDTO> getQuestionsByDifficulty(DifficultyLevel difficulty) {
        return questionBankRepository.findByDifficultyLevelAndIsActive(difficulty, true)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<QuestionBankDTO> getQuestionsByTopic(String topic) {
        return questionBankRepository.findByTopicAndIsActive(topic, true)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<QuestionBankDTO> getQuestionsByLanguage(String language) {
        return questionBankRepository.findByLanguageAndIsActive(language, true)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<String> getAllTopics() {
        return questionBankRepository.findAllTopics();
    }

    @Override
    public List<String> getAllLanguages() {
        return questionBankRepository.findAllLanguages();
    }

    @Override
    public List<QuestionBankDTO> getRandomQuestions(int count) {
        return questionBankRepository.findRandomQuestions(count)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<QuestionBankDTO> getRandomQuestionsByType(QuestionType type, int count) {
        return questionBankRepository.findRandomByType(type.name(), count)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public QuestionBankDTO createQuestion(QuestionBankDTO dto) {
        QuestionBank question = QuestionBank.builder()
                .questionText(dto.getQuestionText())
                .questionType(QuestionType.valueOf(dto.getQuestionType()))
                .optionA(dto.getOptionA())
                .optionB(dto.getOptionB())
                .optionC(dto.getOptionC())
                .optionD(dto.getOptionD())
                .correctAnswer(dto.getCorrectAnswer())
                .marks(dto.getMarks())
                .difficultyLevel(DifficultyLevel.valueOf(dto.getDifficultyLevel()))
                .language(dto.getLanguage())
                .topic(dto.getTopic())
                .explanation(dto.getExplanation())
                .isActive(true)
                .build();

        QuestionBank saved = questionBankRepository.save(question);
        return mapToDTO(saved);
    }

    private QuestionBankDTO mapToDTO(QuestionBank question) {
        return QuestionBankDTO.builder()
                .questionBankId(question.getQuestionBankId())
                .questionText(question.getQuestionText())
                .questionType(question.getQuestionType().toString())
                .optionA(question.getOptionA())
                .optionB(question.getOptionB())
                .optionC(question.getOptionC())
                .optionD(question.getOptionD())
                .correctAnswer(question.getCorrectAnswer())
                .marks(question.getMarks())
                .difficultyLevel(question.getDifficultyLevel().toString())
                .language(question.getLanguage())
                .topic(question.getTopic())
                .explanation(question.getExplanation())
                .isActive(question.getIsActive())
                .build();
    }
}
