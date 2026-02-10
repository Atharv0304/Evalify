# 🔌 REST API Documentation

## Base URL
```
http://localhost:8080/api
```

## Authentication
All protected endpoints require JWT token in Authorization header:
```
Authorization: Bearer <your_jwt_token>
```

---

## 🔐 Authentication Endpoints

### 1. User Login
**POST** `/auth/login`

**Request Headers:**
```
Content-Type: application/json
```

**Request Body:**
```json
{
  "username": "admin",
  "password": "admin123"
}
```

**Success Response (201):**
```json
{
  "success": true,
  "message": "Login successful",
  "data": {
    "token": "eyJhbGciOiJIUzUxMiJ9...",
    "type": "Bearer",
    "userId": 1,
    "username": "admin",
    "email": "admin@onlineexam.com",
    "roleId": "1"
  }
}
```

**Error Response (401):**
```json
{
  "success": false,
  "message": "Login failed",
  "error": "Invalid credentials"
}
```

---

### 2. User Registration
**POST** `/auth/register`

**Request Body:**
```json
{
  "username": "johnstudent",
  "email": "john@example.com",
  "password": "password123",
  "firstName": "John",
  "lastName": "Doe"
}
```

**Success Response (201):**
```json
{
  "success": true,
  "message": "Registration successful. Please login to continue"
}
```

**Error Response (400):**
```json
{
  "success": false,
  "message": "Registration failed",
  "error": "Username already exists"
}
```

---

### 3. Validate Token
**POST** `/auth/validate?token=<token>`

**Success Response:**
```json
{
  "success": true,
  "message": "Token validation",
  "data": true
}
```

---

## 📖 Exam Endpoints

### 1. Get All Exams
**GET** `/exams`

**Query Parameters:** None

**Success Response:**
```json
{
  "success": true,
  "message": "Exams retrieved successfully",
  "data": [
    {
      "examId": 1,
      "examName": "Java Basics",
      "description": "Test your Java knowledge",
      "subject": "Java",
      "totalQuestions": 20,
      "durationMinutes": 60,
      "totalMarks": 100,
      "passingPercentage": 40,
      "createdByUsername": "admin",
      "isPublished": true,
      "isActive": true,
      "startDate": "2024-02-10T10:00:00",
      "endDate": "2024-02-20T18:00:00",
      "createdAt": "2024-02-09T15:30:00"
    }
  ]
}
```

---

### 2. Get Published Exams (For Students)
**GET** `/exams/published`

**Success Response:** Same as above (only published exams)

---

### 3. Get Exam by ID
**GET** `/exams/{examId}`

**Path Parameters:**
- `examId` (integer): ID of the exam

**Success Response:**
```json
{
  "success": true,
  "message": "Exam retrieved successfully",
  "data": {
    "examId": 1,
    "examName": "Java Basics",
    "description": "Test your Java knowledge",
    "subject": "Java",
    "totalQuestions": 20,
    "durationMinutes": 60,
    "totalMarks": 100,
    "passingPercentage": 40,
    "createdByUsername": "admin",
    "isPublished": true,
    "isActive": true,
    "startDate": "2024-02-10T10:00:00",
    "endDate": "2024-02-20T18:00:00",
    "createdAt": "2024-02-09T15:30:00",
    "questions": [
      {
        "questionId": 1,
        "examId": 1,
        "questionText": "What is Java?",
        "questionType": "MULTIPLE_CHOICE",
        "optionA": "A programming language",
        "optionB": "A coffee brand",
        "optionC": "A geographic location",
        "optionD": "All of the above",
        "correctAnswer": "A",
        "marks": 5,
        "difficultyLevel": "EASY",
        "questionNumber": 1,
        "isActive": true
      }
    ]
  }
}
```

---

### 4. Create Exam (Admin Only)
**POST** `/exams`

**Request Headers:**
```
Authorization: Bearer <jwt_token>
Content-Type: application/json
```

**Request Body:**
```json
{
  "examName": "Spring Boot Advanced",
  "description": "Advanced Spring Boot concepts",
  "subject": "Spring Boot",
  "totalQuestions": 30,
  "durationMinutes": 90,
  "totalMarks": 150,
  "passingPercentage": 50,
  "startDate": "2024-02-15T09:00:00",
  "endDate": "2024-02-25T18:00:00"
}
```

**Success Response (201):**
```json
{
  "success": true,
  "message": "Exam created successfully",
  "data": {
    "examId": 5,
    "examName": "Spring Boot Advanced",
    // ... (rest of exam data)
  }
}
```

---

### 5. Update Exam (Admin Only)
**PUT** `/exams/{examId}`

**Request Headers:**
```
Authorization: Bearer <jwt_token>
Content-Type: application/json
```

**Request Body:** (Can update any field)
```json
{
  "examName": "Spring Boot Advanced (Updated)",
  "totalMarks": 160
}
```

**Success Response:**
```json
{
  "success": true,
  "message": "Exam updated successfully",
  "data": { /* updated exam data */ }
}
```

---

### 6. Delete Exam (Admin Only)
**DELETE** `/exams/{examId}`

**Success Response:**
```json
{
  "success": true,
  "message": "Exam deleted successfully"
}
```

---

### 7. Publish Exam (Admin Only)
**PUT** `/exams/{examId}/publish`

**Success Response:**
```json
{
  "success": true,
  "message": "Exam published successfully"
}
```

---

### 8. Unpublish Exam (Admin Only)
**PUT** `/exams/{examId}/unpublish`

**Success Response:**
```json
{
  "success": true,
  "message": "Exam unpublished successfully"
}
```

---

### 9. Search Exams by Subject
**GET** `/exams/search/subject?subject=Java`

**Query Parameters:**
- `subject` (string): Subject to search

**Success Response:** Same as Get All Exams

---

## ❓ Question Endpoints

### 1. Get Questions by Exam
**GET** `/questions/exam/{examId}`

**Path Parameters:**
- `examId` (integer): ID of the exam

**Success Response:**
```json
{
  "success": true,
  "message": "Questions retrieved successfully",
  "data": [
    {
      "questionId": 1,
      "examId": 1,
      "questionText": "What is a class?",
      "questionType": "MULTIPLE_CHOICE",
      "optionA": "A blueprint for objects",
      "optionB": "A method",
      "optionC": "A variable",
      "optionD": "A loop",
      "correctAnswer": "A",
      "marks": 5,
      "difficultyLevel": "MEDIUM",
      "questionNumber": 1,
      "isActive": true
    }
  ]
}
```

---

### 2. Get Question by ID
**GET** `/questions/{questionId}`

**Success Response:** (Single question object)

---

### 3. Create Question (Admin Only)
**POST** `/questions/exam/{examId}`

**Request Body:**
```json
{
  "questionText": "What is encapsulation?",
  "questionType": "MULTIPLE_CHOICE",
  "optionA": "Wrapping data and methods",
  "optionB": "Inheritance concept",
  "optionC": "Polymorphism",
  "optionD": "Abstraction",
  "correctAnswer": "A",
  "marks": 5,
  "difficultyLevel": "HARD"
}
```

**Success Response (201):**
```json
{
  "success": true,
  "message": "Question created successfully",
  "data": { /* question data */ }
}
```

---

### 4. Update Question (Admin Only)
**PUT** `/questions/{questionId}`

**Request Body:** (Can update any field)
```json
{
  "questionText": "What is encapsulation? (Updated)",
  "correctAnswer": "A"
}
```

**Success Response:**
```json
{
  "success": true,
  "message": "Question updated successfully",
  "data": { /* updated question data */ }
}
```

---

### 5. Delete Question (Admin Only)
**DELETE** `/questions/{questionId}`

**Success Response:**
```json
{
  "success": true,
  "message": "Question deleted successfully"
}
```

---

### 6. Get Question Count
**GET** `/questions/count/exam/{examId}`

**Success Response:**
```json
{
  "success": true,
  "message": "Question count retrieved",
  "data": 25
}
```

---

## 📊 Result Endpoints

### 1. Submit Exam
**POST** `/results/exam/{examId}/submit`

**Request Headers:**
```
Authorization: Bearer <jwt_token>
```

**Success Response:**
```json
{
  "success": true,
  "message": "Exam submitted successfully",
  "data": {
    "resultId": 1,
    "examId": 1,
    "examName": "Java Basics",
    "studentId": 2,
    "studentName": "John Doe",
    "totalMarks": 100,
    "obtainedMarks": 75,
    "percentage": 75.0,
    "status": "PASS",
    "totalQuestions": 20,
    "correctAnswers": 15,
    "wrongAnswers": 5,
    "attempts": 1,
    "submittedAt": "2024-02-15T14:30:00"
  }
}
```

---

### 2. Get Result by Exam and Student
**GET** `/results/exam/{examId}/student/{studentId}`

**Path Parameters:**
- `examId` (integer): ID of the exam
- `studentId` (integer): ID of the student

**Success Response:** (Single result object as above)

---

### 3. Get Student's All Results
**GET** `/results/student/{studentId}`

**Path Parameters:**
- `studentId` (integer): ID of the student

**Success Response:**
```json
{
  "success": true,
  "message": "Results retrieved successfully",
  "data": [
    { /* result object 1 */ },
    { /* result object 2 */ }
  ]
}
```

---

### 4. Get Exam's All Results (Admin Only)
**GET** `/results/exam/{examId}`

**Path Parameters:**
- `examId` (integer): ID of the exam

**Success Response:** (Array of result objects)

---

## 👥 User Endpoints

### 1. Get User by ID
**GET** `/users/{userId}`

**Path Parameters:**
- `userId` (integer): ID of the user

**Success Response:**
```json
{
  "success": true,
  "message": "User retrieved successfully",
  "data": {
    "userId": 1,
    "username": "admin",
    "email": "admin@onlineexam.com",
    "firstName": "Admin",
    "lastName": "User",
    "roleName": "ADMIN",
    "isActive": true
  }
}
```

---

### 2. Get All Users (Admin Only)
**GET** `/users`

**Success Response:**
```json
{
  "success": true,
  "message": "Users retrieved successfully",
  "data": [
    { /* user object 1 */ },
    { /* user object 2 */ }
  ]
}
```

---

### 3. Get Users by Role (Admin Only)
**GET** `/users/role/{roleName}`

**Path Parameters:**
- `roleName` (string): ADMIN or STUDENT

**Success Response:** (Array of user objects matching the role)

---

### 4. Update User Profile
**PUT** `/users/{userId}`

**Request Headers:**
```
Authorization: Bearer <jwt_token>
```

**Request Body:**
```json
{
  "firstName": "John",
  "lastName": "Updated",
  "email": "john.updated@example.com"
}
```

**Success Response:**
```json
{
  "success": true,
  "message": "User updated successfully"
}
```

---

### 5. Delete User (Admin Only)
**DELETE** `/users/{userId}`

**Success Response:**
```json
{
  "success": true,
  "message": "User deleted successfully"
}
```

---

### 6. Change Password
**PUT** `/users/{userId}/change-password?oldPassword=old&newPassword=new`

**Query Parameters:**
- `oldPassword` (string): Current password
- `newPassword` (string): New password

**Success Response:**
```json
{
  "success": true,
  "message": "Password changed successfully"
}
```

---

## 📋 Error Responses

### 400 Bad Request
```json
{
  "success": false,
  "message": "Bad Request",
  "error": "Validation failed"
}
```

### 401 Unauthorized
```json
{
  "success": false,
  "message": "Unauthorized",
  "error": "Invalid or expired token"
}
```

### 404 Not Found
```json
{
  "success": false,
  "message": "Not Found",
  "error": "Exam not found"
}
```

### 500 Internal Server Error
```json
{
  "success": false,
  "message": "Internal Server Error",
  "error": "An unexpected error occurred"
}
```

---

## 🧪 Example Workflows

### Student Workflow

1. **Register**
   ```bash
   curl -X POST http://localhost:8080/api/auth/register \
     -H "Content-Type: application/json" \
     -d '{"username":"student1","email":"student@test.com","password":"pass123","firstName":"Jane","lastName":"Doe"}'
   ```

2. **Login**
   ```bash
   curl -X POST http://localhost:8080/api/auth/login \
     -H "Content-Type: application/json" \
     -d '{"username":"student1","password":"pass123"}'
   ```

3. **View Available Exams**
   ```bash
   curl -X GET http://localhost:8080/api/exams/published \
     -H "Authorization: Bearer <your_token>"
   ```

4. **Get Exam Details**
   ```bash
   curl -X GET http://localhost:8080/api/exams/1 \
     -H "Authorization: Bearer <your_token>"
   ```

5. **Submit Exam**
   ```bash
   curl -X POST http://localhost:8080/api/results/exam/1/submit \
     -H "Authorization: Bearer <your_token>"
   ```

6. **View Results**
   ```bash
   curl -X GET http://localhost:8080/api/results/student/2 \
     -H "Authorization: Bearer <your_token>"
   ```

---

## 📊 Status Codes Reference

| Code | Meaning |
|------|---------|
| 200 | OK - Success |
| 201 | Created - Resource created successfully |
| 400 | Bad Request - Invalid input |
| 401 | Unauthorized - Authentication required |
| 403 | Forbidden - Permission denied |
| 404 | Not Found - Resource doesn't exist |
| 500 | Internal Server Error |

---

**API Version**: 1.0  
**Last Updated**: February 2024
