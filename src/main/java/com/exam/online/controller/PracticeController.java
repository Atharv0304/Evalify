package com.exam.online.controller;

import com.exam.online.entity.PracticeAnalytics;
import com.exam.online.entity.User;
import com.exam.online.repository.PracticeAnalyticsRepository;
import com.exam.online.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/practice")
@CrossOrigin(origins = "*")
public class PracticeController {

    @Autowired
    private PracticeAnalyticsRepository analyticsRepository;

    @Autowired
    private UserRepository userRepository;

    @PostMapping("/submit")
    public ResponseEntity<?> submitPractice(@RequestBody Map<String, Object> practiceData, Authentication authentication) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            String username = authentication.getName();
            User user = userRepository.findByUsername(username).orElseThrow();

            String language = (String) practiceData.get("language");
            String level = (String) practiceData.get("level");
            Integer correct = (Integer) practiceData.get("correctAnswers");
            Integer wrong = (Integer) practiceData.get("wrongAnswers");

            // Find or create analytics
            PracticeAnalytics analytics = analyticsRepository
                .findByUserAndLanguageAndLevel(user, language, level)
                .orElse(new PracticeAnalytics());

            if (analytics.getId() == null) {
                analytics.setUser(user);
                analytics.setLanguage(language);
                analytics.setLevel(level);
            }

            // Update stats
            analytics.setTotalAttempts(analytics.getTotalAttempts() + 1);
            analytics.setCorrectAnswers(analytics.getCorrectAnswers() + correct);
            analytics.setWrongAnswers(analytics.getWrongAnswers() + wrong);
            
            int totalQuestions = analytics.getCorrectAnswers() + analytics.getWrongAnswers();
            double accuracy = totalQuestions > 0 ? (analytics.getCorrectAnswers() * 100.0 / totalQuestions) : 0.0;
            analytics.setAccuracyPercentage(accuracy);
            analytics.setLastAttemptDate(LocalDateTime.now());

            analyticsRepository.save(analytics);

            response.put("success", true);
            response.put("accuracy", accuracy);
            response.put("message", "Practice submitted successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/analytics")
    public ResponseEntity<?> getAnalytics(Authentication authentication) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            String username = authentication.getName();
            User user = userRepository.findByUsername(username).orElseThrow();

            List<PracticeAnalytics> analytics = analyticsRepository.findByUser(user);
            
            // Calculate overall stats
            int totalAttempts = analytics.stream().mapToInt(PracticeAnalytics::getTotalAttempts).sum();
            int totalCorrect = analytics.stream().mapToInt(PracticeAnalytics::getCorrectAnswers).sum();
            int totalWrong = analytics.stream().mapToInt(PracticeAnalytics::getWrongAnswers).sum();
            double overallAccuracy = (totalCorrect + totalWrong) > 0 ? 
                (totalCorrect * 100.0 / (totalCorrect + totalWrong)) : 0.0;

            // Find weak and strong areas
            List<PracticeAnalytics> weakAreas = analyticsRepository.findByUserOrderByAccuracyPercentageAsc(user);
            List<Map<String, Object>> weakAreasList = new ArrayList<>();
            List<Map<String, Object>> strongAreasList = new ArrayList<>();

            for (int i = 0; i < Math.min(3, weakAreas.size()); i++) {
                PracticeAnalytics weak = weakAreas.get(i);
                Map<String, Object> weakMap = new HashMap<>();
                weakMap.put("language", weak.getLanguage());
                weakMap.put("level", weak.getLevel());
                weakMap.put("accuracy", weak.getAccuracyPercentage());
                weakAreasList.add(weakMap);
            }

            for (int i = weakAreas.size() - 1; i >= Math.max(0, weakAreas.size() - 3); i--) {
                PracticeAnalytics strong = weakAreas.get(i);
                Map<String, Object> strongMap = new HashMap<>();
                strongMap.put("language", strong.getLanguage());
                strongMap.put("level", strong.getLevel());
                strongMap.put("accuracy", strong.getAccuracyPercentage());
                strongAreasList.add(strongMap);
            }

            response.put("success", true);
            response.put("totalAttempts", totalAttempts);
            response.put("totalCorrect", totalCorrect);
            response.put("totalWrong", totalWrong);
            response.put("overallAccuracy", overallAccuracy);
            response.put("weakAreas", weakAreasList);
            response.put("strongAreas", strongAreasList);
            response.put("allAnalytics", analytics);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}
