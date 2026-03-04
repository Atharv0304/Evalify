# Generate & Import 1000 Questions - Complete Guide

## Distribution Plan

**Total: 1002 questions (167 per language × 6 languages)**

| Language   | Easy | Medium | Hard | Total |
|------------|------|--------|------|-------|
| Java       | 50   | 67     | 50   | 167   |
| Python     | 50   | 67     | 50   | 167   |
| JavaScript | 50   | 67     | 50   | 167   |
| SQL        | 50   | 67     | 50   | 167   |
| C++        | 50   | 67     | 50   | 167   |
| C          | 50   | 67     | 50   | 167   |
| **TOTAL**  | 300  | 402    | 300  | 1002  |

## Step 1: Generate Questions

### Option A: Use Python Script (Recommended)

```bash
cd c:\Users\nikhi\Desktop\Online_Exam
python generate_1000_questions.py
```

This creates `1000_questions_all_languages.json` with 1002 questions.

### Option B: Use ChatGPT

Prompt for each language:
```
Generate 50 EASY [LANGUAGE] MCQs in this JSON format:
[
  {
    "questionText": "question",
    "questionType": "MULTIPLE_CHOICE",
    "optionA": "A",
    "optionB": "B",
    "optionC": "C",
    "optionD": "D",
    "correctAnswer": "correct option",
    "marks": 1,
    "difficultyLevel": "EASY",
    "language": "[LANGUAGE]",
    "topic": "topic"
  }
]
```

Repeat for:
- 50 EASY (marks: 1)
- 67 MEDIUM (marks: 2)
- 50 HARD (marks: 3)

For each language: Java, Python, JavaScript, SQL, C++, C

## Step 2: Import Questions

### Method 1: Postman

1. **Login:**
```
POST http://localhost:9999/api/auth/login
Body: {"username": "your_email", "password": "your_password"}
```

2. **Copy token**

3. **Import all questions:**
```
POST http://localhost:9999/api/question-bank/bulk
Headers:
  Authorization: Bearer <token>
  Content-Type: application/json
Body: [paste entire JSON array from 1000_questions_all_languages.json]
```

### Method 2: cURL

```bash
curl -X POST http://localhost:9999/api/question-bank/bulk \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -H "Content-Type: application/json" \
  -d @1000_questions_all_languages.json
```

### Method 3: Browser Console

1. Login to system
2. Open browser console (F12)
3. Run:

```javascript
// Load JSON file content
const questions = [/* paste JSON array */];

const token = localStorage.getItem('token');

fetch('/api/question-bank/bulk', {
  method: 'POST',
  headers: {
    'Authorization': 'Bearer ' + token,
    'Content-Type': 'application/json'
  },
  body: JSON.stringify(questions)
})
.then(res => res.json())
.then(data => {
  console.log('✅ Imported:', data.message);
  alert('Success! ' + data.message);
});
```

## Step 3: Verify Import

### Check Total Count
```
GET http://localhost:9999/api/question-bank
Authorization: Bearer <token>
```

### Check by Language
```
GET http://localhost:9999/api/question-bank/language/Java
GET http://localhost:9999/api/question-bank/language/Python
GET http://localhost:9999/api/question-bank/language/JavaScript
GET http://localhost:9999/api/question-bank/language/SQL
GET http://localhost:9999/api/question-bank/language/C++
GET http://localhost:9999/api/question-bank/language/C
```

Each should return ~167 questions.

### Check by Difficulty
```
GET http://localhost:9999/api/question-bank/difficulty/EASY
GET http://localhost:9999/api/question-bank/difficulty/MEDIUM
GET http://localhost:9999/api/question-bank/difficulty/HARD
```

## Step 4: Create Test from Question Bank

1. Go to `/admin/create-exam`
2. Enter test details
3. Select language (e.g., Java)
4. Click "Use Question Bank"
5. Select questions (system shows all 167 Java questions)
6. Create test

## Troubleshooting

### Import Fails
- Check token is valid
- Try importing in smaller batches (200 questions at a time)
- Check server logs for errors

### Questions Not Showing
- Verify import was successful
- Check database: `SELECT COUNT(*) FROM question_bank;`
- Refresh browser cache

### Duplicate Questions
- Questions have unique IDs
- Re-importing same questions will create duplicates
- Clear database first if needed: `DELETE FROM question_bank;`

## Files Generated

- `generate_1000_questions.py` - Python script
- `1000_questions_all_languages.json` - Generated questions (1002 total)

## Quick Start Commands

```bash
# 1. Generate questions
python generate_1000_questions.py

# 2. Get token (save output)
curl -X POST http://localhost:9999/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"your_email","password":"your_pass"}'

# 3. Import questions
curl -X POST http://localhost:9999/api/question-bank/bulk \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -H "Content-Type: application/json" \
  -d @1000_questions_all_languages.json

# 4. Verify
curl -X GET http://localhost:9999/api/question-bank/languages \
  -H "Authorization: Bearer YOUR_TOKEN"
```

## Expected Result

After successful import:
- Total questions: 1002
- Each language: 167 questions
- Easy: 300 questions (1 mark each)
- Medium: 402 questions (2 marks each)
- Hard: 300 questions (3 marks each)
- All questions available in question bank for test creation
