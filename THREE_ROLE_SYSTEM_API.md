# Online Exam System - Three-Role Authorization Guide

## System Overview

The Online Exam System now supports a comprehensive three-role authorization system:

### 1. **STUDENT Role** (Test Takers)
- Can register and log in to the system
- View exam invitations sent by test creators
- Accept invitations with password protection
- Take exams and submit answers
- View exam results and performance

### 2. **TEST_CREATOR Role** (Exam Authors)
- Must register for this role specifically
- Account starts in PENDING approval status
- Once approved by admin, can:
  - Create new exams/tests
  - Add questions (MCQ, coding, aptitude) to exams
  - Invite students via email with password-protected access
  - Manage test questions and settings
  - View exam statistics and results

### 3. **ADMIN Role** (System Administrators)
- Manage test creator approvals
- Accept/Reject test creator registration requests with reasons
- View all exams and users in the system
- Manage system-wide settings and permissions

---

## API Endpoints

### Authentication Endpoints
**Base URL:** `/api/auth`

#### 1. User Login (All Roles)
```
POST /api/auth/login
Content-Type: application/json

Request Body:
{
  "username": "john_doe",
  "password": "password123"
}

Response (200 OK):
{
  "success": true,
  "message": "Login successful",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "type": "Bearer",
    "userId": 1,
    "username": "john_doe",
    "email": "john@example.com",
    "roleId": "1"
  }
}
```

#### 2. Student Registration
```
POST /api/auth/register
Content-Type: application/json

Request Body:
{
  "username": "student_name",
  "email": "student@example.com",
  "password": "secure_password",
  "firstName": "John",
  "lastName": "Doe"
}

Response (201 Created):
{
  "success": true,
  "message": "Registration successful. Please login to continue"
}
```

#### 3. Test Creator Registration
```
POST /api/auth/register-as-creator
Content-Type: application/json

Request Body:
{
  "username": "instructor_name",
  "email": "instructor@example.com",
  "password": "secure_password",
  "firstName": "Jane",
  "lastName": "Smith",
  "organization": "XYZ University",
  "department": "Computer Science"
}

Response (201 Created):
{
  "success": true,
  "message": "Registration successful. Your account is pending admin approval. You will be able to create tests once approved.",
  "data": {
    "userId": 5,
    "status": "PENDING_APPROVAL",
    "message": "Please wait for admin approval to create tests"
  }
}
```

#### 4. Validate Token
```
POST /api/auth/validate?token=YOUR_JWT_TOKEN

Response (200 OK):
{
  "success": true,
  "message": "Token validation",
  "data": true
}
```

---

### Admin Approval Endpoints
**Base URL:** `/api/admin/approvals`
**Required Role:** ADMIN
**Authentication:** Bearer Token Required

#### 1. Get All Pending Approvals
```
GET /api/admin/approvals/pending
Authorization: Bearer <jwt_token>

Response (200 OK):
{
  "success": true,
  "message": "Pending approvals retrieved successfully",
  "data": [
    {
      "approvalId": 1,
      "creatorId": 5,
      "creatorUsername": "instructor_name",
      "creatorEmail": "instructor@example.com",
      "creatorName": "Jane Smith",
      "status": "PENDING",
      "approvedByUsername": null,
      "approvalDate": null,
      "rejectionReason": null,
      "createdAt": "2026-02-06T16:30:00"
    }
  ]
}
```

#### 2. Approve Test Creator
```
POST /api/admin/approvals/{creatorId}/approve
Authorization: Bearer <jwt_token>

Response (200 OK):
{
  "success": true,
  "message": "Test creator approved successfully",
  "data": {
    "approvalId": 1,
    "creatorId": 5,
    "creatorUsername": "instructor_name",
    "creatorEmail": "instructor@example.com",
    "creatorName": "Jane Smith",
    "status": "APPROVED",
    "approvedByUsername": "admin_user",
    "approvalDate": "2026-02-06T16:35:00",
    "rejectionReason": null,
    "createdAt": "2026-02-06T16:30:00"
  }
}
```

#### 3. Reject Test Creator
```
POST /api/admin/approvals/{creatorId}/reject
Authorization: Bearer <jwt_token>
Content-Type: application/json

Request Body:
{
  "creatorId": 5,
  "approved": false,
  "rejectionReason": "Organization not verified. Please provide organization verification documents."
}

Response (200 OK):
{
  "success": true,
  "message": "Test creator rejected successfully",
  "data": {
    "approvalId": 1,
    "creatorId": 5,
    "creatorUsername": "instructor_name",
    "creatorEmail": "instructor@example.com",
    "creatorName": "Jane Smith",
    "status": "REJECTED",
    "approvedByUsername": "admin_user",
    "approvalDate": "2026-02-06T16:35:00",
    "rejectionReason": "Organization not verified. Please provide organization verification documents.",
    "createdAt": "2026-02-06T16:30:00"
  }
}
```

#### 4. Get All Approvals (History)
```
GET /api/admin/approvals/all
Authorization: Bearer <jwt_token>

Response (200 OK):
{
  "success": true,
  "message": "All approvals retrieved successfully",
  "data": [
    // List of all approval records (pending, approved, rejected)
  ]
}
```

#### 5. Get Approval Statistics
```
GET /api/admin/approvals/statistics
Authorization: Bearer <jwt_token>

Response (200 OK):
{
  "success": true,
  "message": "Approval statistics retrieved successfully",
  "data": {
    "total": 10,
    "pending": 2,
    "approved": 7,
    "rejected": 1
  }
}
```

---

### Test Creator Endpoints
**Base URL:** `/api/creator`
**Required Role:** TEST_CREATOR (must be APPROVED)
**Authentication:** Bearer Token Required

#### 1. Create New Test/Exam
```
POST /api/creator/exams
Authorization: Bearer <jwt_token>
Content-Type: application/json

Request Body:
{
  "examName": "Advanced Java Programming",
  "description": "Test your Java programming skills",
  "subject": "Java",
  "totalQuestions": 20,
  "durationMinutes": 60,
  "totalMarks": 100,
  "passingPercentage": 40.0,
  "startDate": "2026-02-10T00:00:00",
  "endDate": "2026-02-28T23:59:59"
}

Response (201 Created):
{
  "success": true,
  "message": "Test created successfully",
  "data": {
    "examId": 5,
    "examName": "Advanced Java Programming",
    "description": "Test your Java programming skills",
    "subject": "Java",
    "totalQuestions": 20,
    "durationMinutes": 60,
    "totalMarks": 100,
    "passingPercentage": 40.0,
    "createdByUsername": "instructor_name",
    "isPublished": false,
    "isActive": true,
    "startDate": "2026-02-10T00:00:00",
    "endDate": "2026-02-28T23:59:59",
    "createdAt": "2026-02-06T16:40:00"
  }
}
```

#### 2. Get All My Tests
```
GET /api/creator/exams
Authorization: Bearer <jwt_token>

Response (200 OK):
{
  "success": true,
  "message": "Tests retrieved successfully",
  "data": [
    // List of exams created by this creator
  ]
}
```

#### 3. Update Test
```
PUT /api/creator/exams/{examId}
Authorization: Bearer <jwt_token>
Content-Type: application/json

Request Body:
{
  "examName": "Advanced Java Programming - Updated",
  "durationMinutes": 75,
  "totalMarks": 150
}

Response (200 OK):
{
  "success": true,
  "message": "Test updated successfully",
  "data": {
    // Updated exam details
  }
}
```

#### 4. Publish Test
```
PUT /api/creator/exams/{examId}/publish
Authorization: Bearer <jwt_token>

Response (200 OK):
{
  "success": true,
  "message": "Test published successfully",
  "data": {
    // Published exam details
  }
}
```

#### 5. Add Question to Test
```
POST /api/creator/exams/{examId}/questions
Authorization: Bearer <jwt_token>
Content-Type: application/json

Request Body:
{
  "questionText": "What is the output of the following code?",
  "questionType": "MCQ",
  "optionA": "10",
  "optionB": "20",
  "optionC": "30",
  "optionD": "Compilation Error",
  "correctAnswer": "C",
  "marks": 1,
  "difficultyLevel": "MEDIUM",
  "questionNumber": 1
}

Response (201 Created):
{
  "success": true,
  "message": "Question added successfully",
  "data": {
    "questionId": 15,
    "examId": 5,
    "questionText": "What is the output of the following code?",
    "questionType": "MCQ",
    "optionA": "10",
    "optionB": "20",
    "optionC": "30",
    "optionD": "Compilation Error",
    "correctAnswer": "C",
    "marks": 1,
    "difficultyLevel": "MEDIUM",
    "questionNumber": 1,
    "isActive": true
  }
}
```

#### 6. Get Test Questions
```
GET /api/creator/exams/{examId}/questions
Authorization: Bearer <jwt_token>

Response (200 OK):
{
  "success": true,
  "message": "Questions retrieved successfully",
  "data": [
    // List of questions for this exam
  ]
}
```

#### 7. Invite Student to Test
```
POST /api/creator/exams/{examId}/invite?studentEmail=student@example.com&testPassword=SecurePass123
Authorization: Bearer <jwt_token>

Response (201 Created):
{
  "success": true,
  "message": "Invitation sent to student successfully",
  "data": {
    "invitationId": 1,
    "examId": 5,
    "examName": "Advanced Java Programming",
    "studentEmail": "student@example.com",
    "testPassword": "SecurePass123",
    "status": "PENDING",
    "invitedById": 5,
    "invitedByUsername": "instructor_name",
    "acceptedAt": null,
    "createdAt": "2026-02-06T16:45:00"
  }
}
```

#### 8. View Exam Invitations
```
GET /api/creator/exams/{examId}/invitations
Authorization: Bearer <jwt_token>

Response (200 OK):
{
  "success": true,
  "message": "Invitations retrieved successfully",
  "data": [
    // List of student invitations for this exam
  ]
}
```

#### 9. Revoke Invitation
```
DELETE /api/creator/invitations/{invitationId}
Authorization: Bearer <jwt_token>

Response (200 OK):
{
  "success": true,
  "message": "Invitation revoked successfully"
}
```

---

### Student Endpoints
**Base URL:** `/api/student`
**Required Role:** STUDENT
**Authentication:** Bearer Token Required

#### 1. View My Invitations
```
GET /api/student/invitations
Authorization: Bearer <jwt_token>

Response (200 OK):
{
  "success": true,
  "message": "Invitations retrieved successfully",
  "data": [
    {
      "invitationId": 1,
      "examId": 5,
      "examName": "Advanced Java Programming",
      "studentEmail": "student@example.com",
      "testPassword": "SecurePass123",
      "status": "PENDING",
      "invitedById": 5,
      "invitedByUsername": "instructor_name",
      "acceptedAt": null,
      "createdAt": "2026-02-06T16:45:00"
    }
  ]
}
```

#### 2. Get Invitation Details
```
GET /api/student/invitations/{invitationId}
Authorization: Bearer <jwt_token>

Response (200 OK):
{
  "success": true,
  "message": "Invitation details retrieved successfully",
  "data": {
    // Invitation details
  }
}
```

#### 3. Accept Invitation
```
POST /api/student/invitations/{examId}/accept?testPassword=SecurePass123
Authorization: Bearer <jwt_token>

Response (200 OK):
{
  "success": true,
  "message": "Invitation accepted successfully",
  "data": {
    "invitationId": 1,
    "examId": 5,
    "examName": "Advanced Java Programming",
    "studentEmail": "student@example.com",
    "testPassword": "SecurePass123",
    "status": "ACCEPTED",
    "invitedById": 5,
    "invitedByUsername": "instructor_name",
    "acceptedAt": "2026-02-06T16:50:00",
    "createdAt": "2026-02-06T16:45:00"
  }
}
```

#### 4. View Available Exams
```
GET /api/student/exams
Authorization: Bearer <jwt_token>

Response (200 OK):
{
  "success": true,
  "message": "Available exams retrieved successfully",
  "data": [
    // List of invitations (exams you can take)
  ]
}
```

#### 5. Start Exam (After Acceptance)
```
GET /api/student/exams/{examId}/start
Authorization: Bearer <jwt_token>

Response (200 OK):
{
  "success": true,
  "message": "Exam started successfully",
  "data": {
    "examId": 5,
    "examName": "Advanced Java Programming",
    "description": "Test your Java programming skills",
    "subject": "Java",
    "totalQuestions": 20,
    "durationMinutes": 60,
    "totalMarks": 100,
    "passingPercentage": 40.0,
    "createdByUsername": "instructor_name",
    "isPublished": true,
    "isActive": true,
    "startDate": "2026-02-10T00:00:00",
    "endDate": "2026-02-28T23:59:59",
    "createdAt": "2026-02-06T16:40:00",
    "questions": [
      // List of exam questions
    ]
  }
}
```

#### 6. View My Results
```
GET /api/student/results
Authorization: Bearer <jwt_token>

Response (200 OK):
{
  "success": true,
  "message": "Results retrieved successfully",
  "data": [
    // List of exam results
  ]
}
```

#### 7. View Specific Exam Result
```
GET /api/student/results/{examId}
Authorization: Bearer <jwt_token>

Response (200 OK):
{
  "success": true,
  "message": "Exam result retrieved successfully",
  "data": {
    // Specific exam result details
  }
}
```

---

## User Registration Flow

### For Students:
1. Call `POST /api/auth/register` with STUDENT details
2. Login with `POST /api/auth/login`
3. Receive JWT token
4. Use token to access student endpoints

### For Test Creators:
1. Call `POST /api/auth/register-as-creator` with TEST_CREATOR details
2. Account created with status = PENDING
3. Admin reviews and approves/rejects
4. Once APPROVED, creator can login and create exams
5. If REJECTED, creator can register again after fixing issues

### For Admins:
1. Created directly in database with ADMIN role
2. Login with `POST /api/auth/login`
3. Access admin approval endpoints

---

## Error Responses

### 400 Bad Request
```json
{
  "success": false,
  "message": "Invalid test password"
}
```

### 401 Unauthorized
```json
{
  "success": false,
  "message": "Login failed"
}
```

### 403 Forbidden
```json
{
  "success": false,
  "message": "You don't have permission to perform this action"
}
```

### 404 Not Found
```json
{
  "success": false,
  "message": "Exam not found"
}
```

---

## Database Schema

### test_creator_approvals Table
- `approval_id` (INT, PK)
- `creator_id` (INT, FK to users)
- `status` (ENUM: PENDING, APPROVED, REJECTED)
- `approved_by` (INT, FK to users, nullable)
- `approval_date` (DATETIME, nullable)
- `rejection_reason` (TEXT, nullable)
- `created_at` (DATETIME)
- `updated_at` (DATETIME)

### student_invitations Table
- `invitation_id` (INT, PK)
- `exam_id` (INT, FK to exams)
- `student_email` (VARCHAR, not null)
- `test_password` (VARCHAR, not null)
- `status` (ENUM: PENDING, ACCEPTED, REJECTED)
- `invited_by` (INT, FK to users)
- `accepted_at` (DATETIME, nullable)
- `created_at` (DATETIME)
- `updated_at` (DATETIME)
- UNIQUE constraint on (exam_id, student_email)

---

## Security Considerations

1. **JWT Tokens**: All endpoints (except login and register) require valid JWT tokens
2. **Role-Based Access**: Endpoints are protected with @PreAuthorize annotations
3. **Password Protection**: Student invitations include test passwords
4. **Approval Workflow**: Test creators must be approved before creating exams
5. **Ownership Verification**: Creators can only modify their own exams

---

## Testing the System

### 1. Create Admin User (Database):
```sql
INSERT INTO users (username, email, password, first_name, last_name, role_id, is_active, created_at, updated_at)
VALUES ('admin', 'admin@example.com', 'hashed_password', 'Admin', 'User', 1, true, NOW(), NOW());
```

### 2. Register Test Creator:
```bash
curl -X POST http://localhost:9090/api/auth/register-as-creator \
  -H "Content-Type: application/json" \
  -d '{
    "username": "instructor",
    "email": "instructor@example.com",
    "password": "password123",
    "firstName": "Jane",
    "lastName": "Smith",
    "organization": "University",
    "department": "CS"
  }'
```

### 3. Admin Approves Creator:
```bash
curl -X POST http://localhost:9090/api/admin/approvals/pending \
  -H "Authorization: Bearer ADMIN_JWT_TOKEN"
```

### 4. Creator Creates Exam:
```bash
curl -X POST http://localhost:9090/api/creator/exams \
  -H "Authorization: Bearer CREATOR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "examName": "Java Test",
    "description": "Test Java knowledge",
    "subject": "Java",
    "totalQuestions": 20,
    "durationMinutes": 60,
    "totalMarks": 100,
    "passingPercentage": 40.0
  }'
```

### 5. Creator Invites Student:
```bash
curl -X POST "http://localhost:9090/api/creator/exams/1/invite?studentEmail=student@example.com&testPassword=pass123" \
  -H "Authorization: Bearer CREATOR_JWT_TOKEN"
```

### 6. Student Accepts Invitation:
```bash
curl -X POST "http://localhost:9090/api/student/invitations/1/accept?testPassword=pass123" \
  -H "Authorization: Bearer STUDENT_JWT_TOKEN"
```

---

## Troubleshooting

### Test Creator Can't Create Exams
- Check if creator account is APPROVED in database
- Verify creator has TEST_CREATOR role
- Ensure JWT token is valid and not expired

### Student Not Receiving Invitations
- Verify student email is correct
- Ensure creator sent invitation with correct email
- Check student_invitations table for records

### Admin Can't Approve Creators
- Verify user has ADMIN role
- Ensure JWT token is valid
- Check test_creator_approvals table for pending records

---

## Next Steps

1. **Email Integration**: Implement email notifications for invitations
2. **Frontend Dashboard**: Create UI for test creator and admin dashboards
3. **Question Bank**: Add question bank management features
4. **Analytics**: Add detailed exam analytics and performance reports
5. **Audit Logging**: Track all approval and invitation actions

