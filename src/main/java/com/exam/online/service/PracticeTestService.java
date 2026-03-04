package com.exam.online.service;

import com.exam.online.dto.PracticeTestRequestDTO;
import com.exam.online.dto.AIGeneratedQuestionDTO;
import java.util.List;
import java.util.Map;

public interface PracticeTestService {
    /**
     * Generate practice test with AI questions
     */
    Map<String, Object> generatePracticeTest(PracticeTestRequestDTO request);
    
    /**
     * Submit practice test answers
     */
    Map<String, Object> submitPracticeTest(String sessionId, Map<String, String> answers);
    
    /**
     * Get practice test history for student
     */
    List<Map<String, Object>> getPracticeHistory(String studentEmail);
}
