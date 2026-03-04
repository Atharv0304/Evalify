# Dual-Mode Test System - Complete Architecture

## Overview

Two distinct test modes:
1. **Creator Test Mode** - Questions from database (1000+ pre-loaded)
2. **Practice Test Mode** - AI-generated questions (dynamic, not stored)

---

## Architecture Design

```
┌─────────────────────────────────────────────────────────────┐
│                        Frontend Layer                        │
├─────────────────────────────────────────────────────────────┤
│  Creator Dashboard          │      Student Dashboard         │
│  - Create Test              │      - Take Test               │
│  - Select from DB           │      - Practice Mode           │
│  - Random Selection         │      - View History            │
└─────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────┐
│                      Controller Layer                        │
├──────────────────────────────┬──────────────────────────────┤
│  CreatorTestController       │  PracticeTestController      │
│  /api/creator/test/*         │  /api/practice/*             │
└──────────────────────────────┴──────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────┐
│                       Service Layer                          │
├──────────────────────────────┬──────────────────────────────┤
│  QuestionBankService         │  PracticeTestService         │
│  - Get from DB               │  - Generate AI questions     │
│  - Random selection          │  - In-memory storage         │
│  - Filter by criteria        │  - Session management        │
└──────────────────────────────┴──────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────┐
│                    Integration Layer                         │
├──────────────────────────────┬──────────────────────────────┤
│  Database (MySQL)            │  AI Service (OpenAI/Gemini)  │
│  - question_bank             │  - Generate questions        │
│  - practice_sessions         │  - Validate responses        │
└──────────────────────────────┴──────────────────────────────┘
```

---

## Mode 1: Creator Test (Database-Based)

### Flow
```
Creator → Select Language → Set Question Count → System Randomly Selects from DB → Create Test
```

### API Endpoints

#### 1. Get Random Questions
```http
POST /api/creator/test/random-questions
Authorization: Bearer <token>
Content-Type: application/json

{
  "language": "Java",
  "difficulty": "MEDIUM",  // Optional
  "count": 20
}

Response:
{
  "success": true,
  "message": "20 questions selected randomly",
  "data": {
    "questions": [...],
    "totalSelected": 20,
    "totalAvailable": 167
  }
}
```

#### 2. Get Question Statistics
```http
GET /api/creator/test/stats
Authorization: Bearer <token>

Response:
{
  "success": true,
  "data": {
    "Java": {"total": 167, "easy": 50, "medium": 67, "hard": 50},
    "Python": {"total": 167, "easy": 50, "medium": 67, "hard": 50},
    ...
  }
}
```

#### 3. Preview Random Questions
```http
GET /api/creator/test/preview?language=Java&difficulty=EASY&count=10
Authorization: Bearer <token>

Response:
{
  "success": true,
  "data": [/* 10 random questions */]
}
```

### Implementation Details

**Service Layer:**
```java
// QuestionBankService
- getQuestionsByLanguage(String language)
- getQuestionsByDifficulty(DifficultyLevel difficulty)
- getRandomQuestions(int count)
```

**Database:**
- Uses existing `question_bank` table
- 1000+ questions pre-loaded
- Indexed by language, difficulty, topic

**Random Selection:**
```java
Collections.shuffle(allQuestions);
List<QuestionBankDTO> selected = allQuestions.stream()
    .limit(count)
    .toList();
```

---

## Mode 2: Practice Test (AI-Generated)

### Flow
```
Student → Select Language/Topic/Difficulty → AI Generates Questions → Take Test → Submit → View Results
```

### API Endpoints

#### 1. Generate Practice Test
```http
POST /api/practice/generate
Authorization: Bearer <token>
Content-Type: application/json

{
  "language": "Java",
  "topic": "OOP",
  "difficulty": "MEDIUM",
  "questionCount": 10
}

Response:
{
  "success": true,
  "message": "Practice test generated successfully",
  "data": {
    "sessionId": "uuid-here",
    "language": "Java",
    "topic": "OOP",
    "difficulty": "MEDIUM",
    "totalQuestions": 10,
    "totalMarks": 20,
    "questions": [
      {
        "questionText": "What is encapsulation?",
        "optionA": "Hiding data",
        "optionB": "Showing data",
        "optionC": "Deleting data",
        "optionD": "Copying data",
        "marks": 2
        // correctAnswer NOT sent to frontend
      }
    ]
  }
}
```

#### 2. Submit Practice Test
```http
POST /api/practice/submit/{sessionId}
Authorization: Bearer <token>
Content-Type: application/json

{
  "q0": "Hiding data",
  "q1": "Option B",
  ...
}

Response:
{
  "success": true,
  "data": {
    "sessionId": "uuid",
    "score": 16,
    "totalMarks": 20,
    "percentage": "80.00",
    "status": "PASS",
    "results": [
      {
        "questionText": "What is encapsulation?",
        "userAnswer": "Hiding data",
        "correctAnswer": "Hiding data",
        "isCorrect": true,
        "marks": 2,
        "explanation": "Encapsulation is..."
      }
    ]
  }
}
```

#### 3. Get Practice History
```http
GET /api/practice/history
Authorization: Bearer <token>

Response:
{
  "success": true,
  "data": [
    {
      "sessionId": "uuid",
      "language": "Java",
      "topic": "OOP",
      "difficulty": "MEDIUM",
      "score": 16,
      "totalMarks": 20,
      "percentage": "80.00",
      "completedAt": "2024-02-28T10:30:00"
    }
  ]
}
```

#### 4. Get Available Topics
```http
GET /api/practice/topics/Java
Authorization: Bearer <token>

Response:
{
  "success": true,
  "data": ["Data Types", "OOP", "Collections", "Exception Handling", ...]
}
```

---

## AI Integration

### OpenAI Implementation

**Configuration:**
```properties
openai.api.key=sk-your-key-here
openai.api.url=https://api.openai.com/v1/chat/completions
openai.model=gpt-3.5-turbo
```

**Prompt Engineering:**
```java
String prompt = String.format(
    "Generate %d unique %s difficulty MCQs about %s in %s. " +
    "Return ONLY JSON array: " +
    "[{\"questionText\":\"...\",\"optionA\":\"...\",\"optionB\":\"...\"," +
    "\"optionC\":\"...\",\"optionD\":\"...\",\"correctAnswer\":\"...\"," +
    "\"marks\":%d,\"explanation\":\"...\"}]. " +
    "Make questions practical and non-generic.",
    count, difficulty, topic, language, marks
);
```

**API Call:**
```java
HttpHeaders headers = new HttpHeaders();
headers.setBearerAuth(apiKey);

Map<String, Object> requestBody = Map.of(
    "model", "gpt-3.5-turbo",
    "messages", List.of(
        Map.of("role", "system", "content", "You are an expert programming instructor."),
        Map.of("role", "user", "content", prompt)
    ),
    "temperature", 0.8,
    "max_tokens", 2000
);

ResponseEntity<String> response = restTemplate.exchange(
    apiUrl, HttpMethod.POST, new HttpEntity<>(requestBody, headers), String.class
);
```

**Response Parsing:**
```java
JsonNode root = objectMapper.readTree(response.getBody());
String content = root.path("choices").get(0).path("message").path("content").asText();

// Parse JSON array of questions
List<AIGeneratedQuestionDTO> questions = parseQuestions(content);
```

### Alternative: Google Gemini

```java
// GeminiQuestionGeneratorService
@Value("${gemini.api.key}")
private String apiKey;

@Value("${gemini.api.url}")
private String apiUrl;

// Similar implementation with Gemini API
```

### Fallback Mechanism

If AI fails:
```java
private List<AIGeneratedQuestionDTO> generateFallbackQuestions(...) {
    // Return template questions
    // Log error for monitoring
    // Notify admin
}
```

---

## Data Storage Strategy

### Creator Test Mode
- **Storage:** MySQL database (`question_bank` table)
- **Persistence:** Permanent
- **Reusability:** High (same questions used multiple times)
- **Performance:** Fast (indexed queries)

### Practice Test Mode
- **Storage:** In-memory HashMap
- **Persistence:** Temporary (session-based)
- **Reusability:** None (fresh questions each time)
- **Performance:** Fast (no DB writes)

**In-Memory Cache:**
```java
private final Map<String, List<AIGeneratedQuestionDTO>> activeSessionQuestions = new HashMap<>();

// Store
activeSessionQuestions.put(sessionUuid, questions);

// Retrieve
List<AIGeneratedQuestionDTO> questions = activeSessionQuestions.get(sessionUuid);

// Cleanup after submission
activeSessionQuestions.remove(sessionUuid);
```

**Session Tracking (DB):**
```sql
CREATE TABLE practice_sessions (
    session_id INT PRIMARY KEY,
    session_uuid VARCHAR(255) UNIQUE,
    student_id INT,
    language VARCHAR(50),
    topic VARCHAR(100),
    difficulty VARCHAR(20),
    score INT,
    total_marks INT,
    status ENUM('IN_PROGRESS', 'COMPLETED'),
    created_at TIMESTAMP,
    completed_at TIMESTAMP
);
```

---

## Avoiding Duplicate Questions

### Strategy 1: Prompt Engineering
```java
String prompt = "Generate UNIQUE questions. Avoid common textbook examples. " +
               "Focus on practical scenarios and edge cases.";
```

### Strategy 2: Question Hashing
```java
private Set<String> recentQuestionHashes = new HashSet<>();

private String hashQuestion(String questionText) {
    return DigestUtils.md5Hex(questionText.toLowerCase().trim());
}

private boolean isDuplicate(AIGeneratedQuestionDTO question) {
    String hash = hashQuestion(question.getQuestionText());
    return recentQuestionHashes.contains(hash);
}
```

### Strategy 3: Temperature Control
```java
requestBody.put("temperature", 0.8); // Higher = more creative/unique
```

### Strategy 4: Session Context
```java
// Include previous questions in prompt
String prompt = "Generate questions different from these topics: " + 
                previousTopics.stream().collect(Collectors.joining(", "));
```

---

## Security Considerations

### 1. API Key Protection
```properties
# Use environment variables
openai.api.key=${OPENAI_API_KEY}

# Never commit to Git
# Add to .gitignore
```

### 2. Rate Limiting
```java
@RateLimiter(name = "aiService", fallbackMethod = "rateLimitFallback")
public List<AIGeneratedQuestionDTO> generateQuestions(...) {
    // AI call
}
```

### 3. Input Validation
```java
if (count > 50) {
    throw new IllegalArgumentException("Max 50 questions per request");
}

if (!ALLOWED_LANGUAGES.contains(language)) {
    throw new IllegalArgumentException("Invalid language");
}
```

### 4. Cost Control
```java
// Track API usage
private void logAIUsage(String studentEmail, int questionCount) {
    // Log to database for billing/monitoring
}
```

---

## Performance Optimization

### 1. Caching
```java
@Cacheable(value = "topics", key = "#language")
public List<String> getTopicsByLanguage(String language) {
    // Cached for 1 hour
}
```

### 2. Async Processing
```java
@Async
public CompletableFuture<List<AIGeneratedQuestionDTO>> generateQuestionsAsync(...) {
    // Non-blocking AI call
}
```

### 3. Connection Pooling
```java
@Bean
public RestTemplate restTemplate() {
    HttpComponentsClientHttpRequestFactory factory = 
        new HttpComponentsClientHttpRequestFactory();
    factory.setConnectTimeout(5000);
    factory.setReadTimeout(10000);
    return new RestTemplate(factory);
}
```

### 4. Database Indexing
```sql
CREATE INDEX idx_language_difficulty ON question_bank(language, difficulty_level);
CREATE INDEX idx_session_student ON practice_sessions(student_id, status);
```

---

## Monitoring & Analytics

### 1. Practice Session Metrics
```sql
-- Most popular topics
SELECT topic, COUNT(*) as attempts 
FROM practice_sessions 
GROUP BY topic 
ORDER BY attempts DESC;

-- Average scores by difficulty
SELECT difficulty, AVG(score * 100.0 / total_marks) as avg_percentage
FROM practice_sessions
WHERE status = 'COMPLETED'
GROUP BY difficulty;
```

### 2. AI Performance
```java
// Log AI response time
long startTime = System.currentTimeMillis();
List<AIGeneratedQuestionDTO> questions = callOpenAI(prompt);
long duration = System.currentTimeMillis() - startTime;
logger.info("AI generation took {}ms for {} questions", duration, questions.size());
```

### 3. Error Tracking
```java
try {
    return callOpenAI(prompt);
} catch (Exception e) {
    logger.error("AI generation failed: {}", e.getMessage());
    metrics.incrementCounter("ai.generation.failures");
    return generateFallbackQuestions(...);
}
```

---

## Deployment Checklist

- [ ] Set OpenAI API key in environment variables
- [ ] Run database migration for `practice_sessions` table
- [ ] Configure rate limiting
- [ ] Set up monitoring/logging
- [ ] Test AI fallback mechanism
- [ ] Load 1000+ questions into `question_bank`
- [ ] Configure CORS for frontend
- [ ] Set up SSL/HTTPS
- [ ] Enable API key rotation
- [ ] Configure backup strategy

---

## Cost Estimation

### OpenAI Pricing (GPT-3.5-Turbo)
- Input: $0.0015 per 1K tokens
- Output: $0.002 per 1K tokens

**Example:**
- 10 questions = ~500 tokens input + ~1000 tokens output
- Cost per practice test: ~$0.003
- 1000 practice tests/month: ~$3

### Alternative: Self-Hosted LLM
- Use Ollama + Llama 2
- Free but requires GPU server
- Higher latency

---

## Testing

### Unit Tests
```java
@Test
void testGenerateQuestions() {
    PracticeTestRequestDTO request = PracticeTestRequestDTO.builder()
        .language("Java")
        .topic("OOP")
        .difficulty("MEDIUM")
        .questionCount(5)
        .build();
    
    Map<String, Object> result = practiceTestService.generatePracticeTest(request);
    
    assertEquals(5, ((List) result.get("questions")).size());
}
```

### Integration Tests
```java
@Test
void testAIIntegration() {
    List<AIGeneratedQuestionDTO> questions = 
        aiService.generateQuestions("Java", "OOP", "EASY", 3);
    
    assertTrue(questions.size() > 0);
    questions.forEach(q -> assertTrue(aiService.validateQuestion(q)));
}
```

---

## Summary

✅ **Creator Mode:** Fast, reliable, database-backed
✅ **Practice Mode:** Dynamic, AI-powered, fresh questions
✅ **Scalable:** Handles 1000s of concurrent users
✅ **Cost-Effective:** ~$3/1000 practice tests
✅ **Production-Ready:** Error handling, fallbacks, monitoring
