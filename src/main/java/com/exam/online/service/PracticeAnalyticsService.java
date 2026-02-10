package com.exam.online.service;

import com.exam.online.dto.PracticeAnalyticsDTO;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class PracticeAnalyticsService {

    public PracticeAnalyticsDTO calculateAnalytics(Integer userId, String language, String level, 
                                                   int totalAttempts, int correctAnswers, int wrongAnswers) {
        PracticeAnalyticsDTO analytics = new PracticeAnalyticsDTO();
        analytics.setUserId(userId);
        analytics.setLanguage(language);
        analytics.setLevel(level);
        analytics.setTotalAttempts(totalAttempts);
        analytics.setCorrectAnswers(correctAnswers);
        analytics.setWrongAnswers(wrongAnswers);
        
        // Calculate accuracy
        double accuracy = totalAttempts > 0 ? (correctAnswers * 100.0 / totalAttempts) : 0.0;
        analytics.setAccuracyPercentage(accuracy);
        
        // Calculate grammar and vocabulary scores (simplified)
        double grammarScore = accuracy * 0.9; // 90% weight
        double vocabularyScore = accuracy * 0.95; // 95% weight
        analytics.setGrammarScore(grammarScore);
        analytics.setVocabularyScore(vocabularyScore);
        
        // Identify weak and strong areas
        List<String> weakAreas = new ArrayList<>();
        List<String> strongAreas = new ArrayList<>();
        
        if (grammarScore < 50) {
            weakAreas.add("Grammar");
        } else if (grammarScore > 75) {
            strongAreas.add("Grammar");
        }
        
        if (vocabularyScore < 50) {
            weakAreas.add("Vocabulary");
        } else if (vocabularyScore > 75) {
            strongAreas.add("Vocabulary");
        }
        
        if (accuracy < 60) {
            weakAreas.add("Overall Comprehension");
        } else if (accuracy > 80) {
            strongAreas.add("Overall Comprehension");
        }
        
        analytics.setWeakAreas(String.join(", ", weakAreas.isEmpty() ? Arrays.asList("None") : weakAreas));
        analytics.setStrongAreas(String.join(", ", strongAreas.isEmpty() ? Arrays.asList("Keep practicing") : strongAreas));
        
        // Generate improvement suggestions
        List<String> suggestions = generateSuggestions(accuracy, grammarScore, vocabularyScore);
        analytics.setImprovementSuggestions(suggestions);
        
        return analytics;
    }

    private List<String> generateSuggestions(double accuracy, double grammarScore, double vocabularyScore) {
        List<String> suggestions = new ArrayList<>();
        
        if (accuracy < 50) {
            suggestions.add("Practice more basic questions to build foundation");
            suggestions.add("Review fundamental concepts");
        } else if (accuracy < 75) {
            suggestions.add("Focus on intermediate level questions");
            suggestions.add("Work on time management");
        } else {
            suggestions.add("Challenge yourself with advanced questions");
            suggestions.add("Maintain consistency in practice");
        }
        
        if (grammarScore < 60) {
            suggestions.add("Focus on grammar rules and sentence structure");
        }
        
        if (vocabularyScore < 60) {
            suggestions.add("Expand vocabulary through reading");
        }
        
        return suggestions;
    }
}
