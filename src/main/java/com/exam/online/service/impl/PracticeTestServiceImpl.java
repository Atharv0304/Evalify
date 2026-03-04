package com.exam.online.service.impl;

import com.exam.online.dto.AIGeneratedQuestionDTO;
import com.exam.online.dto.PracticeTestRequestDTO;
import com.exam.online.entity.PracticeSession;
import com.exam.online.entity.User;
import com.exam.online.repository.PracticeSessionRepository;
import com.exam.online.repository.UserRepository;
import com.exam.online.service.AIQuestionGeneratorService;
import com.exam.online.service.PracticeTestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class PracticeTestServiceImpl implements PracticeTestService {

    @Autowired
    private AIQuestionGeneratorService aiQuestionGenerator;

    @Autowired
    private PracticeSessionRepository practiceSessionRepository;

    @Autowired
    private UserRepository userRepository;

    // In-memory cache for active practice sessions (questions not stored in DB)
    private final Map<String, List<AIGeneratedQuestionDTO>> activeSessionQuestions = new HashMap<>();

    @Override
    public Map<String, Object> generatePracticeTest(PracticeTestRequestDTO request) {
        try {
            // Generate AI questions
            List<AIGeneratedQuestionDTO> questions = aiQuestionGenerator.generateQuestions(
                request.getLanguage(),
                request.getTopic(),
                request.getDifficulty(),
                request.getQuestionCount()
            );

            // Create session
            User student = userRepository.findByEmail(request.getStudentEmail())
                .orElseThrow(() -> new RuntimeException("Student not found: " + request.getStudentEmail()));

            String sessionUuid = UUID.randomUUID().toString();
            
            PracticeSession session = PracticeSession.builder()
                .sessionUuid(sessionUuid)
                .student(student)
                .language(request.getLanguage())
                .topic(request.getTopic())
                .difficulty(request.getDifficulty())
                .questionCount(questions.size())
                .totalMarks(questions.stream().mapToInt(AIGeneratedQuestionDTO::getMarks).sum())
                .status(PracticeSession.SessionStatus.IN_PROGRESS)
                .build();

            practiceSessionRepository.save(session);

            // Store questions in memory (not in DB)
            activeSessionQuestions.put(sessionUuid, questions);

            // Send questions with correct answers to frontend (needed for real-time checking)
            List<Map<String, Object>> questionsForFrontend = questions.stream()
                .map(q -> {
                    Map<String, Object> qMap = new HashMap<>();
                    qMap.put("questionText", q.getQuestionText());
                    qMap.put("optionA", q.getOptionA());
                    qMap.put("optionB", q.getOptionB());
                    qMap.put("optionC", q.getOptionC());
                    qMap.put("optionD", q.getOptionD());
                    qMap.put("correctAnswer", q.getCorrectAnswer());
                    qMap.put("marks", q.getMarks());
                    return qMap;
                })
                .collect(Collectors.toList());

            return Map.of(
                "sessionId", sessionUuid,
                "language", request.getLanguage(),
                "topic", request.getTopic(),
                "difficulty", request.getDifficulty(),
                "totalQuestions", questions.size(),
                "totalMarks", session.getTotalMarks(),
                "questions", questionsForFrontend
            );
        } catch (Exception e) {
            System.err.println("Error generating practice test: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Failed to generate practice test: " + e.getMessage(), e);
        }
    }

    @Override
    public Map<String, Object> submitPracticeTest(String sessionId, Map<String, String> answers) {
        // Get session
        PracticeSession session = practiceSessionRepository.findBySessionUuid(sessionId)
            .orElseThrow(() -> new RuntimeException("Session not found"));

        // Get questions from memory
        List<AIGeneratedQuestionDTO> questions = activeSessionQuestions.get(sessionId);
        if (questions == null) {
            throw new RuntimeException("Session expired or invalid");
        }

        // Calculate score
        int score = 0;
        List<Map<String, Object>> results = new ArrayList<>();

        for (int i = 0; i < questions.size(); i++) {
            AIGeneratedQuestionDTO question = questions.get(i);
            String userAnswer = answers.get("q" + i);
            
            if (userAnswer == null) {
                userAnswer = "Not answered";
            }
            
            // Get correct answer text
            String correctAnswerLetter = question.getCorrectAnswer();
            String correctAnswerText = getOptionText(question, correctAnswerLetter);
            
            // Check if correct
            boolean isCorrect = false;
            if (correctAnswerText != null && userAnswer != null) {
                isCorrect = correctAnswerText.trim().equals(userAnswer.trim());
            }

            if (isCorrect) {
                score += question.getMarks();
            }

            results.add(Map.of(
                "questionText", question.getQuestionText(),
                "userAnswer", userAnswer,
                "correctAnswer", correctAnswerText != null ? correctAnswerText : "",
                "isCorrect", isCorrect,
                "marks", question.getMarks(),
                "explanation", question.getExplanation() != null ? question.getExplanation() : ""
            ));
        }

        // Update session
        session.setScore(score);
        session.setStatus(PracticeSession.SessionStatus.COMPLETED);
        session.setCompletedAt(LocalDateTime.now());
        practiceSessionRepository.save(session);

        // Clean up memory
        activeSessionQuestions.remove(sessionId);

        double percentage = session.getTotalMarks() > 0 ? (score * 100.0) / session.getTotalMarks() : 0;

        return Map.of(
            "sessionId", sessionId,
            "score", score,
            "totalMarks", session.getTotalMarks(),
            "percentage", String.format("%.2f", percentage),
            "status", percentage >= 40 ? "PASS" : "FAIL",
            "results", results
        );
    }

    @Override
    public List<Map<String, Object>> getPracticeHistory(String studentEmail) {
        User student = userRepository.findByEmail(studentEmail)
            .orElseThrow(() -> new RuntimeException("Student not found"));

        List<PracticeSession> sessions = practiceSessionRepository
            .findByStudentUserIdAndStatus(student.getUserId(), PracticeSession.SessionStatus.COMPLETED);

        return sessions.stream()
            .map(s -> {
                Map<String, Object> map = new HashMap<>();
                map.put("sessionId", s.getSessionUuid());
                map.put("language", s.getLanguage());
                map.put("topic", s.getTopic());
                map.put("difficulty", s.getDifficulty());
                map.put("score", s.getScore() != null ? s.getScore() : 0);
                map.put("totalMarks", s.getTotalMarks());
                map.put("percentage", s.getScore() != null ? String.format("%.2f", (s.getScore() * 100.0) / s.getTotalMarks()) : "0");
                map.put("completedAt", s.getCompletedAt());
                return map;
            })
            .collect(Collectors.toList());
    }
    
    private String getOptionText(AIGeneratedQuestionDTO question, String letter) {
        switch (letter) {
            case "A": return question.getOptionA();
            case "B": return question.getOptionB();
            case "C": return question.getOptionC();
            case "D": return question.getOptionD();
            default: return null;
        }
    }
}
