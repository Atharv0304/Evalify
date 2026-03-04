# Available API Endpoints - Quick Reference

## Practice Mode Endpoints

### ✅ Generate Practice Test
```
POST /api/practice/generate
Authorization: Bearer <token>
Content-Type: application/json

Body:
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
    "questions": [...]
  }
}
```

### ✅ Submit Practice Test
```
POST /api/practice/submit/{sessionId}
Authorization: Bearer <token>
Content-Type: application/json

Body:
{
  "q0": "Option A",
  "q1": "Option B",
  "q2": "Option C"
}
```

### ✅ Get Practice History
```
GET /api/practice/history
Authorization: Bearer <token>
```

### ✅ Get Topics by Language
```
GET /api/practice/topics/{language}
Authorization: Bearer <token>

Example: GET /api/practice/topics/Java
```

## Creator Mode Endpoints

### ✅ Get Random Questions from Database
```
POST /api/creator/test/random-questions
Authorization: Bearer <token>
Content-Type: application/json

Body:
{
  "language": "Java",
  "difficulty": "MEDIUM",
  "count": 20
}
```

### ✅ Get Question Statistics
```
GET /api/creator/test/stats
Authorization: Bearer <token>
```

### ✅ Preview Random Questions
```
GET /api/creator/test/preview?language=Java&difficulty=EASY&count=10
Authorization: Bearer <token>
```

## Question Bank Endpoints

### ✅ Get All Questions
```
GET /api/question-bank
Authorization: Bearer <token>
```

### ✅ Get Questions by Language
```
GET /api/question-bank/language/Java
Authorization: Bearer <token>
```

### ✅ Get Questions by Type
```
GET /api/question-bank/type/MULTIPLE_CHOICE
Authorization: Bearer <token>
```

### ✅ Get Questions by Difficulty
```
GET /api/question-bank/difficulty/MEDIUM
Authorization: Bearer <token>
```

### ✅ Get All Languages
```
GET /api/question-bank/languages
Authorization: Bearer <token>
```

### ✅ Get All Topics
```
GET /api/question-bank/topics
Authorization: Bearer <token>
```

### ✅ Bulk Import Questions
```
POST /api/question-bank/bulk
Authorization: Bearer <token>
Content-Type: application/json

Body: [array of questions]
```

## Authentication Endpoints

### ✅ Login
```
POST /api/auth/login
Content-Type: application/json

Body:
{
  "username": "user@example.com",
  "password": "password"
}
```

### ✅ Register
```
POST /api/auth/register
Content-Type: application/json

Body:
{
  "username": "user@example.com",
  "password": "password",
  "fullName": "Full Name",
  "role": "STUDENT"
}
```

## Common Errors

### 404 Not Found
- **Wrong endpoint:** Use `/api/practice/generate` NOT `/api/practice/start`
- **Check spelling:** Endpoints are case-sensitive
- **Check method:** POST vs GET

### 401 Unauthorized
- **Missing token:** Add `Authorization: Bearer <token>` header
- **Expired token:** Login again to get new token

### 403 Forbidden
- **Wrong role:** STUDENT can't access creator endpoints
- **Check permissions:** Some endpoints require specific roles

## Frontend Integration Example

```javascript
// Generate Practice Test
async function startPracticeTest() {
  const token = localStorage.getItem('token');
  
  const response = await fetch('/api/practice/generate', {
    method: 'POST',
    headers: {
      'Authorization': 'Bearer ' + token,
      'Content-Type': 'application/json'
    },
    body: JSON.stringify({
      language: 'Java',
      topic: 'OOP',
      difficulty: 'MEDIUM',
      questionCount: 10
    })
  });
  
  const data = await response.json();
  
  if (data.success) {
    console.log('Session ID:', data.data.sessionId);
    console.log('Questions:', data.data.questions);
    // Display questions to user
  } else {
    console.error('Error:', data.message);
  }
}

// Submit Practice Test
async function submitPracticeTest(sessionId, answers) {
  const token = localStorage.getItem('token');
  
  const response = await fetch(`/api/practice/submit/${sessionId}`, {
    method: 'POST',
    headers: {
      'Authorization': 'Bearer ' + token,
      'Content-Type': 'application/json'
    },
    body: JSON.stringify(answers)
  });
  
  const data = await response.json();
  
  if (data.success) {
    console.log('Score:', data.data.score);
    console.log('Percentage:', data.data.percentage);
    console.log('Status:', data.data.status);
    // Display results
  }
}
```

## Testing with Postman

1. **Import Collection:** Create new collection "Online Exam API"
2. **Set Variables:**
   - `baseUrl`: http://localhost:9999
   - `token`: (get from login response)
3. **Test Sequence:**
   - Login → Copy token
   - Generate Practice Test → Copy sessionId
   - Submit Practice Test → View results

## Available Languages
- Java
- Python
- JavaScript
- SQL
- C++
- C

## Available Topics (Java)
- Data Types
- OOP
- Collections
- Exception Handling
- Multithreading
- Streams
- JDBC

## Available Difficulties
- EASY (1 mark per question)
- MEDIUM (2 marks per question)
- HARD (3 marks per question)
