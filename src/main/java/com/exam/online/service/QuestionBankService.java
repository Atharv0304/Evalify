package com.exam.online.service;

import com.exam.online.entity.QuestionBank;
import com.exam.online.repository.QuestionBankRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class QuestionBankService {
    private final QuestionBankRepository questionBankRepository;
    private static final int MAX_QUESTIONS_PER_LANGUAGE = 100;

    @Transactional
    public QuestionBank addQuestion(QuestionBank questionBank) {
        Long count = questionBankRepository.countByCreatorIdAndLanguageAndIsActiveTrue(
            questionBank.getCreatorId(), questionBank.getLanguage());
        
        if (count >= MAX_QUESTIONS_PER_LANGUAGE) {
            throw new RuntimeException("Maximum " + MAX_QUESTIONS_PER_LANGUAGE + " questions allowed per language");
        }
        
        return questionBankRepository.save(questionBank);
    }

    public List<QuestionBank> getQuestionsByLanguage(Integer creatorId, String language) {
        // Return all active questions for the language (shared question bank)
        return questionBankRepository.findByLanguageAndIsActiveTrue(language);
    }

    public Long getQuestionCount(Integer creatorId, String language) {
        return questionBankRepository.countByCreatorIdAndLanguageAndIsActiveTrue(creatorId, language);
    }

    @Transactional
    public void deleteQuestion(Integer questionBankId) {
        questionBankRepository.deleteById(questionBankId);
    }
}
