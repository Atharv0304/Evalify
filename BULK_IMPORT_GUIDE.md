# Bulk Import Questions Guide

## API Endpoint
```
POST /api/question-bank/bulk
Authorization: Bearer <token>
Content-Type: application/json
```

## Import via Postman

1. **Login first** to get token:
```
POST http://localhost:9999/api/auth/login
Body: {"username": "creator@example.com", "password": "password"}
```

2. **Copy the token** from response

3. **Import questions**:
```
POST http://localhost:9999/api/question-bank/bulk
Headers:
  Authorization: Bearer <your_token>
  Content-Type: application/json
Body: [paste JSON array from java_mcqs_sample.json]
```

## Import via cURL

```bash
curl -X POST http://localhost:9999/api/question-bank/bulk \
  -H "Authorization: Bearer YOUR_TOKEN_HERE" \
  -H "Content-Type: application/json" \
  -d @java_mcqs_sample.json
```

## Import via JavaScript (Browser Console)

```javascript
const token = localStorage.getItem('token');
const questions = [/* paste JSON array */];

fetch('/api/question-bank/bulk', {
  method: 'POST',
  headers: {
    'Authorization': 'Bearer ' + token,
    'Content-Type': 'application/json'
  },
  body: JSON.stringify(questions)
})
.then(res => res.json())
.then(data => console.log(data));
```

## Sample JSON Format

```json
[
  {
    "questionText": "What is the size of int in Java?",
    "questionType": "MULTIPLE_CHOICE",
    "optionA": "2 bytes",
    "optionB": "4 bytes",
    "optionC": "8 bytes",
    "optionD": "16 bytes",
    "correctAnswer": "4 bytes",
    "marks": 1,
    "difficultyLevel": "EASY",
    "language": "Java",
    "topic": "Data Types"
  }
]
```

## Generate 1000 Questions

I've provided 30 sample questions. To generate 1000 questions (300 Easy, 400 Medium, 300 Hard):

### Option 1: Use AI Tools
- ChatGPT: "Generate 300 Easy Java MCQs in JSON format with fields: questionText, questionType, optionA-D, correctAnswer, marks, difficultyLevel, language, topic"
- Repeat for Medium and Hard

### Option 2: Python Script
```python
import json

questions = []
for i in range(300):
    questions.append({
        "questionText": f"Easy Java Question {i+1}",
        "questionType": "MULTIPLE_CHOICE",
        "optionA": "Option A",
        "optionB": "Option B",
        "optionC": "Option C",
        "optionD": "Option D",
        "correctAnswer": "Option A",
        "marks": 1,
        "difficultyLevel": "EASY",
        "language": "Java",
        "topic": "Java Basics"
    })

with open('java_easy.json', 'w') as f:
    json.dump(questions, f, indent=2)
```

### Option 3: Use Existing Question Banks
- Download from GitHub repositories
- Convert from CSV/Excel to JSON
- Use online MCQ generators

## Verify Import

```
GET /api/question-bank/language/Java
Authorization: Bearer <token>
```

Should return all imported Java questions.

## Files Included

- `java_mcqs_sample.json` - 30 sample questions (15 Easy, 10 Medium, 5 Hard)
- Use this as template to create more questions

## Next Steps

1. Import sample questions using Postman/cURL
2. Verify questions appear in `/api/question-bank/language/Java`
3. Create test and select questions from bank
4. Generate remaining 970 questions using AI or scripts
5. Import in batches of 100-200 questions
