# CREATOR EXAM SYSTEM - API DOCUMENTATION

## 🎯 Overview
Complete creator-controlled exam system where creators have full control over exam creation, student access, and result monitoring.

---

## 🔐 AUTHENTICATION

### 1. Register as Creator
```http
POST /api/auth/register-as-creator
Content-Type: application/json

{
  "username": "creator1",
  "email": "creator@example.com",
  "password": "password123",
  "firstName": "John",
  "lastName": "Doe"
}
```

### 2. Login
```http
POST /api/auth/login
Content-Type: application/json

{
  "username": "creator1",
  "password": "password123"
}
```

**Response:**
```json
{
  "success": true,
  "data": {
    "token": "eyJhbGc...",
    "userId": 1,
    "username": "creator1",
    "roleId": "3"
  }
}
```

---

## 📝 CREATOR APIs

### 1. Create Exam
```http
POST /api/creator/exams
Authorization: Bearer {token}
Content-Type: application/json

{
  "examTitle": "Java Programming Test",
  "description": "Mid-term exam for Java course",
  "totalMarks": 100,
  "timeLimitMinutes": 60,
  "startDate": "2024-03-01T10:00:00",
  "endDate": "2024-03-01T12:00:00",
  "allowedStudentEmails": [
    "student1@example.com",
    "student2@example.com",
    "student3@example.com"
  ],
  "questionIds": [1, 2, 3, 4, 5, 6, 7, 8, 9, 10]
}
```

**Response:**
```json
{
  "success": true,
  "data": {
    "examId": 1,
    "examPassword": "A7K9M2X5",
    "message": "Exam created successfully. Share the password with students."
  }
}
```

### 2. Get My Exams
```http
GET /api/creator/exams
Authorization: Bearer {token}
```

**Response:**
```json
{
  "success": true,
  "data": [
    {
      "examId": 1,
      "examTitle": "Java Programming Test",
      "totalMarks": 100,
      "timeLimitMinutes": 60,
      "isPublished": false,
      "questionCount": 10,
      "allowedStudents": 3,
      "examPassword": "A7K9M2X5",
      "createdAt": "2024-02-10T10:00:00"
    }
  ]
}
```

### 3. Publish Exam
```http
PUT /api/creator/exams/1/publish
Authorization: Bearer {token}
```

**Response:**
```json
{
  "success": true,
  "data": {
    "message": "Exam published successfully",
    "examPassword": "A7K9M2X5"
  }
}
```

### 4. View Exam Results
```http
GET /api/creator/exams/1/results
Authorization: Bearer {token}
```

**Response:**
```json
{
  "success": true,
  "data": [
    {
      "studentName": "Alice Smith",
      "studentEmail": "student1@example.com",
      "score": 85,
      "totalMarks": 100,
      "percentage": 85.00,
      "timeTakenMinutes": 45,
      "submittedAt": "2024-03-01T10:45:00"
    },
    {
      "studentName": "Bob Johnson",
      "studentEmail": "student2@example.com",
      "score": 92,
      "totalMarks": 100,
      "percentage": 92.00,
      "timeTakenMinutes": 50,
      "submittedAt": "2024-03-01T10:50:00"
    }
  ]
}
```

---

## 👨‍🎓 STUDENT APIs

### 1. Start Exam
```http
POST /api/student/exams/1/start
Content-Type: application/json

{
  "studentEmail": "student1@example.com",
  "studentName": "Alice Smith",
  "examPassword": "A7K9M2X5"
}
```

**Response:**
```json
{
  "success": true,
  "data": {
    "attemptId": 1,
    "examTitle": "Java Programming Test",
    "timeLimitMinutes": 60,
    "totalMarks": 100,
    "questions": [
      {
        "questionId": 1,
        "questionText": "What is the size of int in Java?",
        "optionA": "8 bits",
        "optionB": "16 bits",
        "optionC": "32 bits",
        "optionD": "64 bits",
        "marks": 1
      }
    ]
  }
}
```

**Error Responses:**
- Email not allowed: `"You are not authorized to take this exam"`
- Wrong password: `"Invalid exam password"`
- Already attempted: `"You have already attempted this exam"`
- Exam not started: `"Exam has not started yet"`
- Exam ended: `"Exam has ended"`

### 2. Submit Exam
```http
POST /api/student/exams/submit
Content-Type: application/json

{
  "attemptId": 1,
  "answers": [
    {
      "questionId": 1,
      "selectedAnswer": "C"
    },
    {
      "questionId": 2,
      "selectedAnswer": "A"
    }
  ]
}
```

**Response:**
```json
{
  "success": true,
  "data": {
    "score": 85,
    "totalMarks": 100,
    "percentage": 85.00,
    "timeTaken": 45,
    "message": "Exam submitted successfully"
  }
}
```

---

## 🔒 SECURITY FEATURES

1. **Email Whitelist**: Only allowed emails can access exam
2. **Password Protection**: 8-character secure password (A-Z, 0-9)
3. **One Attempt Only**: Students cannot retake exam
4. **JWT Authentication**: Creator APIs require valid token
5. **Auto-Submit**: Exam submits when time expires
6. **Creator Ownership**: Only creator can view their exam results

---

## 📊 DATABASE SCHEMA

```sql
creator_exams
├── exam_id (PK)
├── creator_id (FK → users)
├── exam_title
├── description
├── total_marks
├── time_limit_minutes
├── start_date
├── end_date
├── exam_password
└── is_published

allowed_student_emails
├── id (PK)
├── exam_id (FK → creator_exams)
└── student_email

exam_questions_mapping
├── id (PK)
├── exam_id (FK → creator_exams)
├── question_id (FK → questions)
└── question_order

student_exam_attempts
├── attempt_id (PK)
├── exam_id (FK → creator_exams)
├── student_email
├── student_name
├── started_at
├── submitted_at
├── time_taken_minutes
├── score
├── total_marks
├── percentage
└── is_completed

student_exam_answers
├── answer_id (PK)
├── attempt_id (FK → student_exam_attempts)
├── question_id (FK → questions)
├── selected_answer
├── is_correct
└── marks_obtained
```

---

## 🚀 INSTALLATION

1. Run database schema:
```bash
mysql -u root -p online_exam_db < creator_system_schema.sql
```

2. Compile and run:
```bash
mvn clean compile spring-boot:run
```

3. Or use the installer:
```bash
install-creator-system.bat
```

---

## ✅ TESTING WORKFLOW

### Creator Flow:
1. Register/Login as CREATOR
2. Create exam with questions
3. Add allowed student emails
4. Publish exam
5. Share exam password with students
6. Monitor results

### Student Flow:
1. Receive exam password from creator
2. Enter email + password to start
3. Answer questions within time limit
4. Submit or auto-submit
5. View score immediately

---

## 📝 NOTES

- Exam password is auto-generated (8 chars)
- Students must be in allowed email list
- One attempt per student per exam
- Timer runs on client side
- Auto-submit on time expiry
- Results visible to creator only
- Creator can filter results by exam

---

**Version**: 1.0.0
**Status**: ✅ Production Ready
