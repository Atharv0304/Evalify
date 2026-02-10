package com.exam.online.service;

import com.exam.online.dto.PracticeQuestionDTO;
import com.exam.online.dto.PracticeSessionRequest;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
public class AIQuestionGeneratorService {
    
    @Value("${openai.api.key}")
    private String apiKey;
    
    @Value("${openai.api.url}")
    private String apiUrl;
    
    @Value("${openai.model}")
    private String model;
    
    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    // In-memory session storage
    private Map<String, List<PracticeQuestionDTO>> activeSessions = new HashMap<>();
    
    public Map<String, Object> generatePracticeSession(PracticeSessionRequest request, String userId) {
        try {
            // Generate questions using AI
            List<PracticeQuestionDTO> questions = generateQuestions(
                request.getLanguage(),
                request.getTopics(),
                request.getDifficulty(),
                request.getQuestionCount()
            );
            
            // Validate exact count
            if (questions.size() != request.getQuestionCount()) {
                throw new RuntimeException("Failed to generate exact number of questions");
            }
            
            // Store in session
            String sessionId = UUID.randomUUID().toString();
            activeSessions.put(sessionId, questions);
            
            return Map.of(
                "success", true,
                "sessionId", sessionId,
                "totalQuestions", questions.size(),
                "message", "Generated " + questions.size() + " unique questions"
            );
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate questions: " + e.getMessage());
        }
    }
    
    private List<PracticeQuestionDTO> generateQuestions(String language, List<String> topics, 
                                                         String difficulty, int count) {
        String prompt = buildPrompt(language, topics, difficulty, count);
        
        try {
            System.out.println("[AI] Calling OpenAI API...");
            String response = callOpenAI(prompt);
            System.out.println("[AI] Response received: " + response.substring(0, Math.min(200, response.length())));
            
            List<PracticeQuestionDTO> questions = parseQuestionsFromResponse(response, count);
            
            for (PracticeQuestionDTO q : questions) {
                q.setLanguage(language);
                q.setTopic(topics.isEmpty() ? language : topics.get(0));
                q.setDifficulty(difficulty);
            }
            
            return questions;
        } catch (Exception e) {
            System.err.println("[AI] Error: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("AI question generation failed. Please configure a valid OpenAI API key in application.properties.");
        }
    }
    
    private String buildPrompt(String language, List<String> topics, String difficulty, int count) {
        return "SYSTEM INSTRUCTION:\n" +
               "You are NOT allowed to use template questions.\n" +
               "You are NOT allowed to use placeholder options.\n" +
               "You MUST generate real exam-ready MCQ questions.\n" +
               "If you cannot generate real options, return an ERROR instead of a question.\n\n" +
               "TASK:\n" +
               "Generate " + count + " REAL " + language + " MCQ questions.\n\n" +
               "INPUT:\n" +
               "Language: " + language + "\n" +
               "Topic: " + String.join(", ", topics) + "\n" +
               "Difficulty: " + difficulty + "\n\n" +
               "MANDATORY RULES:\n" +
               "- NEVER generate questions like:\n" +
               "  \"What is " + String.join(", ", topics) + " in " + language + "?\"\n" +
               "- NEVER use:\n" +
               "  \"Option A\", \"Option B\", \"Option C\", \"Option D\"\n" +
               "- NEVER mention:\n" +
               "  \"Enable OpenAI API\"\n" +
               "  \"This is a template question\"\n\n" +
               "Each question MUST include:\n" +
               "1. A meaningful question\n" +
               "2. 4 real answer options\n" +
               "3. Exactly ONE correct option\n" +
               "4. A clear explanation\n\n" +
               "Question types must include:\n" +
               "- Conceptual MCQs\n" +
               "- Output-based MCQs\n" +
               "- Simple code-tracing MCQs\n\n" +
               "OUTPUT FORMAT:\n" +
               "Return ONLY JSON. No text, no comments, no markdown.\n\n" +
               "[\n" +
               "  {\n" +
               "    \"question\": \"What is the output of print(len('Python'))?\"" +
               ",\n" +
               "    \"options\": {\n" +
               "      \"A\": \"5\"" +
               ",\n" +
               "      \"B\": \"6\"" +
               ",\n" +
               "      \"C\": \"7\"" +
               ",\n" +
               "      \"D\": \"Error\"\n" +
               "    },\n" +
               "    \"correct\": \"B\"" +
               ",\n" +
               "    \"explanation\": \"The string 'Python' contains 6 characters.\"\n" +
               "  }\n" +
               "]\n\n" +
               "FAIL-SAFE RULE:\n" +
               "If you cannot generate REAL questions with REAL options,\n" +
               "return ONLY this JSON:\n" +
               "{\"error\": \"TEMPLATE_MODE_DETECTED\"}";
    }
    
    private String callOpenAI(String prompt) throws Exception {
        System.out.println("[AI] API Key: " + (apiKey != null ? apiKey.substring(0, 20) + "..." : "NULL"));
        System.out.println("[AI] API URL: " + apiUrl);
        System.out.println("[AI] Model: " + model);
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);
        
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", model);
        requestBody.put("messages", List.of(
            Map.of("role", "system", "content", "You are a programming question generator. Generate questions in valid JSON format only."),
            Map.of("role", "user", "content", prompt)
        ));
        requestBody.put("temperature", 0.8);
        requestBody.put("max_tokens", 4000);
        
        try {
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
            System.out.println("[AI] Sending request to OpenAI...");
            ResponseEntity<String> response = restTemplate.exchange(apiUrl, HttpMethod.POST, entity, String.class);
            System.out.println("[AI] Response status: " + response.getStatusCode());
            
            JsonNode root = objectMapper.readTree(response.getBody());
            return root.path("choices").get(0).path("message").path("content").asText();
        } catch (Exception e) {
            System.err.println("[AI] OpenAI API call failed: " + e.getClass().getName() + ": " + e.getMessage());
            throw e;
        }
    }
    
    private List<PracticeQuestionDTO> parseQuestionsFromResponse(String response, int expectedCount) {
        try {
            String jsonStr = response.replaceAll("```json\\s*", "").replaceAll("```\\s*", "").trim();
            JsonNode questionsArray = objectMapper.readTree(jsonStr);
            List<PracticeQuestionDTO> questions = new ArrayList<>();
            
            for (int i = 0; i < questionsArray.size() && i < expectedCount; i++) {
                JsonNode q = questionsArray.get(i);
                JsonNode options = q.path("options");
                
                PracticeQuestionDTO dto = new PracticeQuestionDTO();
                dto.setId((long) (i + 1));
                dto.setQuestionText(q.path("question").asText());
                dto.setOptionA(options.path("A").asText());
                dto.setOptionB(options.path("B").asText());
                dto.setOptionC(options.path("C").asText());
                dto.setOptionD(options.path("D").asText());
                dto.setCorrectAnswer(q.path("correct").asText());
                dto.setExplanation(q.path("explanation").asText());
                dto.setCurrentQuestion(i + 1);
                dto.setTotalQuestions(expectedCount);
                
                questions.add(dto);
            }
            
            return questions;
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse AI response: " + e.getMessage());
        }
    }
    
    private List<PracticeQuestionDTO> generateTemplateQuestions(String language, List<String> topics, 
                                                                  String difficulty, int count) {
        throw new RuntimeException("AI question generation failed. Please configure a valid OpenAI API key in application.properties.");
    }

    
    public PracticeQuestionDTO getQuestion(String sessionId, int questionIndex) {
        List<PracticeQuestionDTO> questions = activeSessions.get(sessionId);
        if (questions == null || questionIndex >= questions.size()) {
            throw new RuntimeException("Invalid session or question index");
        }
        return questions.get(questionIndex);
    }
    
    public Map<String, Object> checkAnswer(String sessionId, int questionIndex, String userAnswer) {
        List<PracticeQuestionDTO> questions = activeSessions.get(sessionId);
        if (questions == null || questionIndex >= questions.size()) {
            throw new RuntimeException("Invalid session or question");
        }
        
        PracticeQuestionDTO q = questions.get(questionIndex);
        boolean isCorrect = q.getCorrectAnswer().equalsIgnoreCase(userAnswer);
        
        return Map.of(
            "correct", isCorrect,
            "correctAnswer", q.getCorrectAnswer(),
            "explanation", q.getExplanation(),
            "hasNext", questionIndex + 1 < questions.size()
        );
    }
    
    public void endSession(String sessionId) {
        activeSessions.remove(sessionId);
    }
}
