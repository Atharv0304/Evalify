# Question Bank API Documentation

## Overview
Creators can store up to 100 MCQ questions per programming language and select from them when creating exams.

## API Endpoints

### 1. Add Question to Bank
**POST** `/api/question-bank`

**Request Body:**
```json
{
  "language": "Java",
  "questionText": "What is polymorphism?",
  "optionA": "Method overloading",
  "optionB": "Method overriding",
  "optionC": "Both A and B",
  "optionD": "None",
  "correctAnswer": "C",
  "marks": 2
}
```

**Response:**
```json
{
  "message": "Question added",
  "questionBankId": 1
}
```

### 2. Get Questions by Language
**GET** `/api/question-bank/language/{language}`

**Example:** `/api/question-bank/language/Java`

**Response:**
```json
[
  {
    "questionBankId": 1,
    "language": "Java",
    "questionText": "What is polymorphism?",
    "optionA": "Method overloading",
    "optionB": "Method overriding",
    "optionC": "Both A and B",
    "optionD": "None",
    "correctAnswer": "C",
    "marks": 2
  }
]
```

### 3. Get Question Count
**GET** `/api/question-bank/count/{language}`

**Example:** `/api/question-bank/count/Java`

**Response:**
```json
{
  "language": "Java",
  "count": 25,
  "remaining": 75
}
```

### 4. Delete Question
**DELETE** `/api/question-bank/{questionBankId}`

**Response:**
```json
{
  "message": "Question deleted"
}
```

### 5. Create Exam from Question Bank
**POST** `/api/exams/from-bank`

**Request Body:**
```json
{
  "examName": "Java Fundamentals Test",
  "description": "Basic Java concepts",
  "subject": "Java Programming",
  "durationMinutes": 60,
  "passingPercentage": 40,
  "language": "Java",
  "selectedQuestionBankIds": [1, 2, 3, 4, 5]
}
```

**Response:**
```json
{
  "success": true,
  "message": "Exam created from question bank",
  "data": {
    "examId": 10,
    "examName": "Java Fundamentals Test",
    "totalQuestions": 5,
    "totalMarks": 10
  }
}
```

## Workflow

1. **Creator adds questions to bank** (up to 100 per language)
2. **Creator checks available questions** by language
3. **Creator selects questions** to include in exam
4. **System creates exam** with selected questions
5. **Exam is ready** for publishing

## Limits
- Maximum 100 questions per language per creator
- Only MCQ questions supported
- Questions are reusable across multiple exams
