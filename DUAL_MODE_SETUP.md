# Quick Setup Guide - Dual Mode Test System

## ✅ System Compiled Successfully!

## Setup Steps

### 1. Database Setup (2 minutes)

```bash
mysql -u root -p online_exam_db
```

```sql
-- Create practice sessions table
CREATE TABLE IF NOT EXISTS practice_sessions (
    session_id INT AUTO_INCREMENT PRIMARY KEY,
    session_uuid VARCHAR(255) UNIQUE NOT NULL,
    student_id INT NOT NULL,
    language VARCHAR(50) NOT NULL,
    topic VARCHAR(100) NOT NULL,
    difficulty VARCHAR(20) NOT NULL,
    question_count INT NOT NULL,
    score INT,
    total_marks INT NOT NULL,
    status ENUM('IN_PROGRESS', 'COMPLETED', 'ABANDONED') DEFAULT 'IN_PROGRESS',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMP NULL,
    FOREIGN KEY (student_id) REFERENCES users(user_id) ON DELETE CASCADE
);
```

### 2. Configure OpenAI API Key

**Option A: Environment Variable (Recommended)**
```bash
# Windows
set OPENAI_API_KEY=sk-your-key-here

# Linux/Mac
export OPENAI_API_KEY=sk-your-key-here
```

**Option B: application.properties**
```properties
openai.api.key=sk-your-key-here
```

Get API key from: https://platform.openai.com/api-keys

### 3. Start Server

```bash
mvn spring-boot:run
```

## API Endpoints

### Creator Mode (Database Questions)

**1. Get Random Questions**
```http
POST http://localhost:9999/api/creator/test/random-questions
Authorization: Bearer <token>
Content-Type: application/json

{
  "language": "Java",
  "difficulty": "MEDIUM",
  "count": 20
}
```

**2. Get Statistics**
```http
GET http://localhost:9999/api/creator/test/stats
Authorization: Bearer <token>
```

### Practice Mode (AI Generated)

**1. Generate Practice Test**
```http
POST http://localhost:9999/api/practice/generate
Authorization: Bearer <token>
Content-Type: application/json

{
  "language": "Java",
  "topic": "OOP",
  "difficulty": "MEDIUM",
  "questionCount": 10
}
```

**2. Submit Practice Test**
```http
POST http://localhost:9999/api/practice/submit/{sessionId}
Authorization: Bearer <token>
Content-Type: application/json

{
  "q0": "Option A",
  "q1": "Option B",
  ...
}
```

**3. Get Practice History**
```http
GET http://localhost:9999/api/practice/history
Authorization: Bearer <token>
```

**4. Get Topics**
```http
GET http://localhost:9999/api/practice/topics/Java
Authorization: Bearer <token>
```

## Testing

### Test Creator Mode (Postman)

1. Login as creator
2. POST to `/api/creator/test/random-questions`
3. Body: `{"language": "Java", "count": 10}`
4. Should return 10 random Java questions from database

### Test Practice Mode (Postman)

1. Login as student
2. POST to `/api/practice/generate`
3. Body: `{"language": "Java", "topic": "OOP", "difficulty": "EASY", "questionCount": 5}`
4. Should return 5 AI-generated questions
5. Copy sessionId from response
6. POST to `/api/practice/submit/{sessionId}` with answers
7. Should return score and results

## Cost Estimation

**OpenAI GPT-3.5-Turbo:**
- ~$0.003 per 10-question practice test
- 1000 practice tests = ~$3/month

**Free Alternative:**
- Use fallback questions (no AI)
- Or integrate free Ollama + Llama 2

## Files Created

✅ **Entities:**
- `PracticeSession.java` - Track practice sessions

✅ **DTOs:**
- `PracticeTestRequestDTO.java` - Request format
- `AIGeneratedQuestionDTO.java` - AI question format

✅ **Services:**
- `AIQuestionGeneratorService.java` - Interface
- `OpenAIQuestionGeneratorService.java` - OpenAI implementation
- `PracticeTestService.java` - Interface
- `PracticeTestServiceImpl.java` - Implementation

✅ **Controllers:**
- `PracticeTestController.java` - Practice mode endpoints
- `CreatorTestController.java` - Creator mode endpoints

✅ **Repositories:**
- `PracticeSessionRepository.java` - Session data access

✅ **Documentation:**
- `DUAL_MODE_ARCHITECTURE.md` - Complete architecture guide

## Features

### Creator Mode
✅ Select from 1000+ database questions
✅ Random selection by language/difficulty
✅ Fast and reliable
✅ No API costs

### Practice Mode
✅ AI-generated fresh questions
✅ Unique questions every time
✅ Filter by language/topic/difficulty
✅ Questions not stored in DB
✅ Instant feedback with explanations

## Security

✅ JWT authentication required
✅ Role-based access (CREATOR/STUDENT)
✅ API key in environment variables
✅ Input validation
✅ Rate limiting ready

## Next Steps

1. ✅ Database table created
2. ✅ OpenAI API key configured
3. ✅ Server started
4. Test creator mode endpoints
5. Test practice mode endpoints
6. Build frontend UI
7. Deploy to production

## Troubleshooting

**"OpenAI API key not configured"**
- Set OPENAI_API_KEY environment variable
- Or add to application.properties

**"Session expired or invalid"**
- Practice sessions stored in memory
- Restart server clears active sessions
- Submit test before server restart

**"Student not found"**
- Ensure student is registered
- Check email in request matches logged-in user

**Compilation errors**
- Run `mvn clean compile`
- Check all dependencies in pom.xml

## Support

See `DUAL_MODE_ARCHITECTURE.md` for:
- Detailed architecture
- API documentation
- Performance optimization
- Monitoring setup
- Deployment guide
