# Question Bank System - Implementation Guide

## Overview
A global question bank system that allows creators to:
- Browse 100+ questions by type (MCQ, Code Tracing, Output Based, etc.)
- Filter questions by difficulty, topic, and type
- Randomly select questions for exams
- Create exams from pre-existing questions

## Database Setup

Run the SQL script:
```bash
mysql -u root -p online_exam_db < src/main/resources/database/question_bank_schema.sql
```

## API Endpoints

### Get All Questions
```
GET /api/question-bank
Authorization: Bearer <creator_token>
```

### Filter by Language
```
GET /api/question-bank/language/{language}
Languages: Java, SQL, Python, JavaScript, C++, etc.
Example: /api/question-bank/language/SQL
```

### Get All Languages
```
GET /api/question-bank/languages
Returns: ["Java", "SQL", "Python", "JavaScript"]
```

### Filter by Question Type
```
GET /api/question-bank/type/{type}
Types: MULTIPLE_CHOICE, TRUE_FALSE, SHORT_ANSWER, OUTPUT_BASED, CODE_TRACE, ERROR_IDENTIFICATION
```

### Filter by Difficulty
```
GET /api/question-bank/difficulty/{difficulty}
Levels: EASY, MEDIUM, HARD
```

### Filter by Topic
```
GET /api/question-bank/topic/{topic}
Example: /api/question-bank/topic/Java%20Basics
```

### Get All Topics
```
GET /api/question-bank/topics
```

### Get Random Questions
```
GET /api/question-bank/random?count=10
Returns 10 random questions
```

### Get Random Questions by Type
```
GET /api/question-bank/random/type/CODE_TRACE?count=5
Returns 5 random CODE_TRACE questions
```

### Create Question
```
POST /api/question-bank
{
  "questionText": "What is polymorphism?",
  "questionType": "MULTIPLE_CHOICE",
  "optionA": "Many forms",
  "optionB": "Single form",
  "optionC": "No form",
  "optionD": "Abstract form",
  "correctAnswer": "Many forms",
  "marks": 2,
  "difficultyLevel": "MEDIUM",
  "topic": "OOP",
  "language": "Java"
}
```

## Usage Example

### Creator Workflow:

1. **Browse Questions**
```javascript
fetch('/api/question-bank/type/CODE_TRACE', {
  headers: { 'Authorization': 'Bearer ' + token }
})
.then(res => res.json())
.then(data => console.log(data.data)); // Shows all code tracing questions
```

2. **Get Random Questions**
```javascript
fetch('/api/question-bank/random?count=20', {
  headers: { 'Authorization': 'Bearer ' + token }
})
.then(res => res.json())
.then(data => {
  // data.data contains 20 random questions
  // Creator can select which ones to add to exam
});
```

3. **Create Exam from Selected Questions**
```javascript
const selectedIds = [1, 5, 12, 18, 23]; // Question bank IDs

fetch('/api/exams/from-question-bank', {
  method: 'POST',
  headers: {
    'Authorization': 'Bearer ' + token,
    'Content-Type': 'application/json'
  },
  body: JSON.stringify({
    examName: "Java Fundamentals Test",
    description: "Test on Java basics",
    subject: "Java",
    durationMinutes: 30,
    passingPercentage: 60,
    selectedQuestionBankIds: selectedIds
  })
});
```

## Features

✅ **Random Question Selection** - Questions shuffled every time student takes exam
✅ **Filter by Type** - MCQ, Code Tracing, Output Based, Error Identification
✅ **Filter by Difficulty** - Easy, Medium, Hard
✅ **Filter by Topic** - Java Basics, OOP, Data Structures, etc.
✅ **Bulk Question Import** - Add 100+ questions to bank
✅ **Reusable Questions** - Same question can be used in multiple exams

## Question Types

1. **MULTIPLE_CHOICE** - Standard MCQ with 4 options
2. **TRUE_FALSE** - Boolean questions
3. **SHORT_ANSWER** - Text-based answers
4. **OUTPUT_BASED** - Predict code output
5. **CODE_TRACE** - Trace code execution
6. **ERROR_IDENTIFICATION** - Find bugs in code

## Next Steps

1. Run database schema to create `question_bank` table
2. Add sample questions (5 included in schema)
3. Add more questions via API or SQL INSERT
4. Test endpoints with Postman
5. Build frontend UI for question selection
