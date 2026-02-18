# Test Creation Workflow API

## Overview
Simplified 3-step process for creators to create tests with questions.

## Workflow Steps

### Step 1: Create Test
Creator provides test details including name, password, allowed students, marks per question, and duration.

**POST** `/api/test-creation/create`

**Request Body:**
```json
{
  "testName": "Java Fundamentals Quiz",
  "testPassword": "java2024",
  "allowedEmails": [
    "student1@example.com",
    "student2@example.com",
    "student3@example.com"
  ],
  "marksPerQuestion": 2,
  "durationHours": 1
}
```

**Response:**
```json
{
  "examId": 15,
  "testName": "Java Fundamentals Quiz",
  "marksPerQuestion": 2,
  "message": "Test created. Now add questions."
}
```

---

### Step 2: Add Questions
Creator adds MCQ questions one by one. Each question gets the marks specified in Step 1.

**POST** `/api/test-creation/add-question?marksPerQuestion=2`

**Request Body:**
```json
{
  "examId": 15,
  "questionText": "What is polymorphism in Java?",
  "optionA": "Method overloading",
  "optionB": "Method overriding",
  "optionC": "Both A and B",
  "optionD": "None of the above",
  "correctAnswer": "C"
}
```

**Response:**
```json
{
  "questionAdded": true,
  "totalQuestions": 1,
  "totalMarks": 2
}
```

**Repeat this step** for each question you want to add.

---

### Step 3: Complete Test
When all questions are added, complete the test to publish it.

**POST** `/api/test-creation/complete/15`

**Response:**
```json
{
  "message": "Test created successfully!",
  "examId": 15,
  "testName": "Java Fundamentals Quiz",
  "totalQuestions": 10,
  "totalMarks": 20
}
```

---

## Complete Example Flow

```bash
# Step 1: Create Test
curl -X POST http://localhost:8081/api/test-creation/create \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "testName": "Java Basics Test",
    "testPassword": "java123",
    "allowedEmails": ["student1@test.com", "student2@test.com"],
    "marksPerQuestion": 2,
    "durationHours": 1
  }'

# Response: { "examId": 15, ... }

# Step 2: Add Question 1
curl -X POST "http://localhost:8081/api/test-creation/add-question?marksPerQuestion=2" \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "examId": 15,
    "questionText": "What is Java?",
    "optionA": "Programming Language",
    "optionB": "Coffee",
    "optionC": "Island",
    "optionD": "All of the above",
    "correctAnswer": "A"
  }'

# Step 2: Add Question 2
curl -X POST "http://localhost:8081/api/test-creation/add-question?marksPerQuestion=2" \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "examId": 15,
    "questionText": "What is OOP?",
    "optionA": "Object Oriented Programming",
    "optionB": "Object Oriented Process",
    "optionC": "None",
    "optionD": "Both",
    "correctAnswer": "A"
  }'

# ... Add more questions ...

# Step 3: Complete Test
curl -X POST http://localhost:8081/api/test-creation/complete/15 \
  -H "Authorization: Bearer YOUR_TOKEN"

# Response: { "message": "Test created successfully!", ... }
```

---

## Features

✅ **Test Password Protection** - Only students with password can access
✅ **Email Whitelist** - Restrict test to specific student emails
✅ **Uniform Marks** - All questions get same marks
✅ **Duration in Hours** - Easy to specify test duration
✅ **Auto Calculation** - Total marks and questions calculated automatically
✅ **Published on Complete** - Test becomes available after completion

---

## Student Access

Students can only take the test if:
1. Their email is in the allowed list
2. They provide the correct test password
3. Test is published (completed)

---

## Database Tables

### `exams`
- Stores test details
- `test_password` - Encrypted password
- `duration_minutes` - Converted from hours
- `total_questions` - Auto-calculated
- `total_marks` - Auto-calculated

### `exam_allowed_students`
- Stores allowed student emails per exam
- Links exam_id with student_email

### `questions`
- Stores MCQ questions
- Each question linked to exam
- Marks per question as specified

---

## Error Handling

**No questions added:**
```json
{
  "error": "Add at least one question"
}
```

**Invalid exam ID:**
```json
{
  "error": "Exam not found"
}
```

**Unauthorized:**
```json
{
  "error": "Access denied. TEST_CREATOR role required"
}
```
