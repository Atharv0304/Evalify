package com.exam.online.service;

import com.exam.online.dto.PracticeQuestionDTO;
import com.exam.online.dto.PracticeSessionRequest;
import com.exam.online.entity.PracticeQuestion;
import com.exam.online.repository.PracticeQuestionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class PracticeService {
    
    @Autowired
    private PracticeQuestionRepository practiceQuestionRepository;
    
    // Store active practice sessions in memory (use Redis in production)
    private Map<String, List<PracticeQuestion>> activeSessions = new HashMap<>();
    
    public Map<String, Object> startPracticeSession(PracticeSessionRequest request, String userId) {
        // Validate request
        if (request.getQuestionCount() > 50) {
            throw new RuntimeException("Maximum 50 questions allowed");
        }
        
        List<PracticeQuestion> questions;
        
        // Try to fetch questions with topic filter
        if (request.getTopics() != null && !request.getTopics().isEmpty()) {
            questions = practiceQuestionRepository.findRandomQuestions(
                    request.getLanguage(),
                    request.getTopics(),
                    request.getDifficulty(),
                    request.getQuestionCount()
            );
        } else {
            // Fallback: fetch without topic filter
            questions = practiceQuestionRepository.findRandomQuestionsByLanguageAndDifficulty(
                    request.getLanguage(),
                    request.getDifficulty(),
                    request.getQuestionCount()
            );
        }
        
        // Validate we got exactly the requested number
        if (questions.size() < request.getQuestionCount()) {
            throw new RuntimeException("Not enough questions available. Found " + questions.size() + 
                    " questions, but " + request.getQuestionCount() + " were requested. Please select fewer questions or different topics.");
        }
        
        // Ensure exactly the requested count
        if (questions.size() > request.getQuestionCount()) {
            questions = questions.subList(0, request.getQuestionCount());
        }
        
        // Store session
        String sessionId = UUID.randomUUID().toString();
        activeSessions.put(sessionId, questions);
        
        return Map.of(
                "success", true,
                "sessionId", sessionId,
                "totalQuestions", questions.size(),
                "message", "Practice session started with " + questions.size() + " questions"
        );
    }
    
    public PracticeQuestionDTO getQuestion(String sessionId, int questionIndex) {
        List<PracticeQuestion> questions = activeSessions.get(sessionId);
        if (questions == null || questions.isEmpty()) {
            throw new RuntimeException("Session not found or expired");
        }
        
        if (questionIndex < 0 || questionIndex >= questions.size()) {
            throw new RuntimeException("Invalid question index");
        }
        
        PracticeQuestion q = questions.get(questionIndex);
        
        PracticeQuestionDTO dto = new PracticeQuestionDTO();
        dto.setId(q.getId());
        dto.setQuestionText(q.getQuestionText());
        dto.setOptionA(q.getOptionA());
        dto.setOptionB(q.getOptionB());
        dto.setOptionC(q.getOptionC());
        dto.setOptionD(q.getOptionD());
        dto.setLanguage(q.getLanguage());
        dto.setTopic(q.getTopic());
        dto.setDifficulty(q.getDifficulty().name());
        dto.setQuestionType(q.getQuestionType().name());
        dto.setCurrentQuestion(questionIndex + 1);
        dto.setTotalQuestions(questions.size());
        
        return dto;
    }
    
    public Map<String, Object> checkAnswer(String sessionId, int questionIndex, String userAnswer) {
        List<PracticeQuestion> questions = activeSessions.get(sessionId);
        if (questions == null || questionIndex >= questions.size()) {
            throw new RuntimeException("Invalid session or question");
        }
        
        PracticeQuestion q = questions.get(questionIndex);
        boolean isCorrect = q.getCorrectAnswer().equalsIgnoreCase(userAnswer);
        
        return Map.of(
                "correct", isCorrect,
                "correctAnswer", q.getCorrectAnswer(),
                "explanation", q.getExplanation() != null ? q.getExplanation() : "No explanation available",
                "hasNext", questionIndex + 1 < questions.size()
        );
    }
    
    public List<String> getTopicsByLanguage(String language) {
        return practiceQuestionRepository.findTopicsByLanguage(language);
    }
    
    public void endSession(String sessionId) {
        activeSessions.remove(sessionId);
    }
    
    public Map<String, Object> getQuestionsCountByLanguage() {
        Map<String, Object> result = new HashMap<>();
        String[] languages = {"Java", "Python", "C", "C++", "JavaScript"};
        
        for (String lang : languages) {
            long count = practiceQuestionRepository.findByLanguageAndIsActiveTrue(lang).size();
            result.put(lang, count);
        }
        
        result.put("success", true);
        return result;
    }
}
