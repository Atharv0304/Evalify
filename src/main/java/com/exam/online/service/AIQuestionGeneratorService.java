package com.exam.online.service;

import com.exam.online.dto.AIGeneratedQuestionDTO;
import java.util.List;

public interface AIQuestionGeneratorService {
    /**
     * Generate questions using AI based on parameters
     */
    List<AIGeneratedQuestionDTO> generateQuestions(
        String language, 
        String topic, 
        String difficulty, 
        int count
    );
    
    /**
     * Validate generated questions
     */
    boolean validateQuestion(AIGeneratedQuestionDTO question);
}
