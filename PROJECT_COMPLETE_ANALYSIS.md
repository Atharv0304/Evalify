# 📚 Online Examination System - Complete Project Analysis

## 🎯 Project Overview

**Name**: Online Examination System  
**Version**: 1.0.0  
**Port**: 9999  
**Database**: MySQL (localhost:3306/online_exam_db)  
**Status**: Production Ready ✅

### Purpose
A comprehensive, role-based online examination platform supporting three user types:
- **Students** (Free registration with email verification)
- **Test Creators** (Paid registration - ₹500 via Razorpay)
- **Admins** (Full system access)

---

## 🏗️ Technology Stack

### Backend
- **Framework**: Spring Boot 3.1.5
- **Java Version**: 17
- **Security**: Spring Security + JWT (HS512)
- **ORM**: Spring Data JPA / Hibernate
- **Database**: MySQL 8.0
- **Build Tool**: Maven 3.8+
- **Password Encryption**: BCrypt (strength 10)

### Frontend
- **Template Engine**: Thymeleaf
- **UI Framework**: Bootstrap 5
- **JavaScript**: ES6+ with Fetch API
- **Icons**: Font Awesome

### Third-Party Integrations
- **Payment Gateway**: Razorpay (₹500 subscription)
- **Email Service**: Spring Mail (Gmail SMTP)
- **JWT Library**: io.jsonwebtoken (jjwt 0.11.5)

---

## 📁 Project Structure

```
com.exam.online/
├── config/                          # Configuration classes
│   ├── SecurityConfig.java          # Spring Security + JWT setup
│   └── CustomUserDetailsService.java # User authentication
│
├── controller/                      # REST API Controllers (20+)
│   ├── AuthController.java          # Login, registration, OTP verification
│   ├── ExamController.java          # Exam CRUD operations
│   ├── QuestionController.java      # Question management
│   ├── ResultController.java        # Result submission & retrieval
│   ├── CreatorController.java       # Creator-specific operations
│   ├── PaymentController.java       # Razorpay payment handling
│   ├── TestInvitationController.java # Student whitelisting
│   ├── PracticeController.java      # Practice mode
│   └── ... (12 more controllers)
│
├── dto/                             # Data Transfer Objects (35+)
│   ├── ApiResponse.java             # Standard API response wrapper
│   ├── LoginRequest.java            # Login credentials
│   ├── LoginResponse.java           # JWT token response
│   ├── RegisterRequest.java         # Student registration
│   ├── ExamDTO.java                 # Exam data transfer
│   ├── QuestionDTO.java             # Question data transfer
│   └── ... (29 more DTOs)
│
├── entity/                          # JPA Entities (25+)
│   ├── User.java                    # System users
│   ├── Role.java                    # User roles (ADMIN, STUDENT, TEST_CREATOR)
│   ├── Exam.java                    # Examination details
│   ├── Question.java                # Exam questions
│   ├── Result.java                  # Exam results
│   ├── Payment.java                 # Payment records
│   ├── Creator.java                 # Test creator details
│   ├── StudentInvitation.java       # Whitelist management
│   ├── PracticeQuestion.java        # Question bank
│   └── ... (16 more entities)
│
├── repository/                      # Spring Data JPA Repositories (25+)
│   ├── UserRepository.java
│   ├── ExamRepository.java
│   ├── QuestionRepository.java
│   ├── ResultRepository.java
│   └── ... (21 more repositories)
│
├── service/                         # Business Logic Layer
│   ├── impl/                        # Service implementations
│   │   ├── AuthServiceImpl.java    # Authentication logic
│   │   ├── ExamServiceImpl.java    # Exam management
│   │   └── ... (7 more implementations)
│   ├── AuthService.java
│   ├── ExamService.java
│   ├── EmailService.java            # Email notifications
│   ├── PaymentService.java          # Razorpay integration
│   └── ... (20+ service interfaces)
│
├── security/                        # Security Components
│   ├── JwtTokenProvider.java       # JWT generation & validation
│   ├── JwtAuthenticationFilter.java # JWT request filter
│   ├── JwtAuthenticationEntryPoint.java # Auth error handler
│   └── TestAccessTokenFilter.java  # Test access control
│
├── exception/                       # Exception Handling
│   ├── GlobalExceptionHandler.java # Centralized error handling
│   ├── ResourceNotFoundException.java
│   ├── BadRequestException.java
│   └── UnauthorizedException.java
│
└── OnlineExamSystemApplication.java # Main application entry point
```

---

## 🔐 Security Architecture

### JWT Authentication Flow
1. User submits credentials to `/api/auth/login`
2. Server validates credentials using Spring Security
3. JWT token generated with:
   - **Algorithm**: HS512
   - **Validity**: 24 hours (86400000 ms)
   - **Claims**: userId, username, email, role
4. Token stored in localStorage on client
5. Token sent in `Authorization: Bearer <token>` header
6. JwtAuthenticationFilter validates token on each request
7. SecurityContext populated with user authorities

### Password Security
- **Encryption**: BCrypt with strength 10
- **Validation**: Minimum 8 characters
- **Storage**: Never stored in plain text
- **Test Passwords**: Also encrypted for exam access

### Role-Based Access Control (RBAC)

#### Student Role (STUDENT)
- ✅ Free registration with email OTP
- ✅ Take published exams
- ✅ Take practice tests
- ✅ View own results
- ✅ Access password-protected tests
- ✅ Access whitelisted tests
- ❌ Cannot create/edit exams
- ❌ Cannot view other students' results

#### Test Creator Role (TEST_CREATOR)
- ✅ Paid registration (₹500 via Razorpay)
- ✅ Create unlimited exams
- ✅ Add/edit/delete questions
- ✅ Set test passwords
- ✅ Whitelist specific students
- ✅ View all results for their tests
- ✅ Publish/unpublish exams
- ✅ Create batches and invite students
- ❌ Cannot modify other creators' tests

#### Admin Role (ADMIN)
- ✅ All creator permissions
- ✅ Manage all users
- ✅ View/edit/delete any exam
- ✅ System-wide analytics
- ✅ Approve test creator registrations

---

## 📊 Database Schema

### Core Tables

#### 1. roles
```sql
- role_id (PK, INT, AUTO_INCREMENT)
- role_name (VARCHAR(50), UNIQUE) -- ADMIN, STUDENT, TEST_CREATOR
- description (VARCHAR(255))
- created_at (DATETIME)
```

#### 2. users
```sql
- user_id (PK, INT, AUTO_INCREMENT)
- username (VARCHAR(100), UNIQUE)
- email (VARCHAR(100), UNIQUE)
- password (VARCHAR(255)) -- BCrypt encrypted
- first_name (VARCHAR(100))
- last_name (VARCHAR(100))
- role_id (FK -> roles)
- is_active (BOOLEAN, DEFAULT TRUE)
- email_verified (BOOLEAN, DEFAULT FALSE)
- created_at (DATETIME)
- updated_at (DATETIME)
```

#### 3. exams
```sql
- exam_id (PK, INT, AUTO_INCREMENT)
- exam_name (VARCHAR(200))
- description (TEXT)
- subject (VARCHAR(100))
- total_questions (INT)
- duration_minutes (INT, DEFAULT 60)
- total_marks (INT)
- passing_percentage (INT, DEFAULT 40)
- test_password (VARCHAR(100)) -- Encrypted
- is_practice_mode (BOOLEAN, DEFAULT FALSE)
- requires_whitelist (BOOLEAN, DEFAULT FALSE)
- created_by (FK -> users)
- is_published (BOOLEAN, DEFAULT FALSE)
- is_active (BOOLEAN, DEFAULT TRUE)
- start_date (DATETIME)
- end_date (DATETIME)
- created_at (DATETIME)
- updated_at (DATETIME)
```

#### 4. questions
```sql
- question_id (PK, INT, AUTO_INCREMENT)
- exam_id (FK -> exams)
- question_text (TEXT)
- question_type (ENUM: MULTIPLE_CHOICE, TRUE_FALSE, SHORT_ANSWER, etc.)
- option_a (VARCHAR(500))
- option_b (VARCHAR(500))
- option_c (VARCHAR(500))
- option_d (VARCHAR(500))
- correct_answer (VARCHAR(500))
- marks (INT, DEFAULT 1)
- difficulty_level (ENUM: EASY, MEDIUM, HARD)
- language (VARCHAR(50))
- topic (VARCHAR(100))
- explanation (TEXT)
- question_number (INT)
- is_active (BOOLEAN, DEFAULT TRUE)
- created_at (DATETIME)
- updated_at (DATETIME)
```

#### 5. results
```sql
- result_id (PK, INT, AUTO_INCREMENT)
- exam_id (FK -> exams)
- student_id (FK -> users)
- total_marks (INT)
- obtained_marks (INT, DEFAULT 0)
- percentage (DECIMAL(5,2))
- status (ENUM: PASS, FAIL, PENDING)
- total_questions (INT)
- correct_answers (INT)
- wrong_answers (INT)
- attempts (INT, DEFAULT 1)
- submitted_at (DATETIME)
- created_at (DATETIME)
- updated_at (DATETIME)
- UNIQUE(exam_id, student_id)
```

#### 6. payments
```sql
- id (PK, INT, AUTO_INCREMENT)
- user_id (FK -> users)
- razorpay_order_id (VARCHAR(100))
- razorpay_payment_id (VARCHAR(100))
- razorpay_signature (VARCHAR(255))
- amount (DOUBLE)
- currency (VARCHAR(10), DEFAULT 'INR')
- status (ENUM: CREATED, SUCCESS, FAILED)
- created_at (DATETIME)
- paid_at (DATETIME)
```

#### 7. student_invitations (Whitelist)
```sql
- invitation_id (PK, INT, AUTO_INCREMENT)
- exam_id (FK -> exams)
- student_email (VARCHAR(100))
- test_password (VARCHAR(100))
- status (ENUM: PENDING, ACCEPTED, REJECTED)
- invited_by (FK -> users)
- accepted_at (DATETIME)
- created_at (DATETIME)
- updated_at (DATETIME)
```

#### 8. pending_registrations
```sql
- id (PK, INT, AUTO_INCREMENT)
- username (VARCHAR(100), UNIQUE)
- email (VARCHAR(100), UNIQUE)
- password (VARCHAR(255)) -- Encrypted
- first_name (VARCHAR(100))
- last_name (VARCHAR(100))
- email_otp (VARCHAR(10))
- email_verified (BOOLEAN, DEFAULT FALSE)
- phone_verified (BOOLEAN, DEFAULT FALSE)
- created_at (DATETIME)
- expires_at (DATETIME)
```

#### 9. practice_questions (Question Bank)
```sql
- id (PK, INT, AUTO_INCREMENT)
- question_text (TEXT)
- question_type (ENUM)
- option_a (VARCHAR(500))
- option_b (VARCHAR(500))
- option_c (VARCHAR(500))
- option_d (VARCHAR(500))
- correct_answer (VARCHAR(500))
- marks (INT)
- difficulty_level (ENUM)
- language (VARCHAR(50))
- topic (VARCHAR(100))
- explanation (TEXT)
- is_active (BOOLEAN)
- created_at (DATETIME)
```

---

## 🔌 API Endpoints

### Authentication Endpoints

#### POST /api/auth/login
**Description**: User login  
**Request Body**:
```json
{
  "username": "student1",
  "password": "password123"
}
```
**Response**:
```json
{
  "success": true,
  "message": "Login successful",
  "data": {
    "token": "eyJhbGciOiJIUzUxMiJ9...",
    "type": "Bearer",
    "userId": 2,
    "username": "student1",
    "email": "student@example.com",
    "roleId": "2"
  }
}
```

#### POST /api/auth/register
**Description**: Student registration  
**Request Body**:
```json
{
  "username": "newstudent",
  "email": "student@example.com",
  "password": "password123",
  "firstName": "John",
  "lastName": "Doe"
}
```

#### POST /api/auth/verify-otp
**Description**: Verify email with OTP  
**Request Body**:
```json
{
  "email": "student@example.com",
  "otp": "123456"
}
```

### Exam Endpoints

#### GET /api/exams/published
**Description**: Get all published exams (for students)  
**Auth**: Optional  
**Response**: Array of ExamDTO objects

#### GET /api/exams/{examId}
**Description**: Get exam details with questions  
**Auth**: Required  
**Response**: ExamDTO with questions array

#### POST /api/exams
**Description**: Create new exam (Creator/Admin only)  
**Auth**: Required (TEST_CREATOR or ADMIN role)  
**Request Body**:
```json
{
  "examName": "Java Fundamentals",
  "description": "Test your Java knowledge",
  "subject": "Java",
  "totalQuestions": 20,
  "durationMinutes": 60,
  "totalMarks": 100,
  "passingPercentage": 40
}
```

#### PUT /api/exams/{examId}/publish
**Description**: Publish exam (Admin only)  
**Auth**: Required (ADMIN role)

### Question Endpoints

#### POST /api/questions/exam/{examId}
**Description**: Add question to exam (Admin only)  
**Auth**: Required (ADMIN role)  
**Request Body**:
```json
{
  "questionText": "What is Java?",
  "questionType": "MULTIPLE_CHOICE",
  "optionA": "A programming language",
  "optionB": "A coffee brand",
  "optionC": "An island",
  "optionD": "All of the above",
  "correctAnswer": "A",
  "marks": 5,
  "difficultyLevel": "EASY"
}
```

#### GET /api/questions/exam/{examId}
**Description**: Get all questions for an exam  
**Auth**: Required

### Result Endpoints

#### POST /api/results/exam/{examId}/submit
**Description**: Submit exam and calculate result  
**Auth**: Required (STUDENT role)

#### GET /api/results/student/{studentId}
**Description**: Get all results for a student  
**Auth**: Required (STUDENT or ADMIN role)

#### GET /api/results/exam/{examId}
**Description**: Get all results for an exam (Admin only)  
**Auth**: Required (ADMIN role)

### Payment Endpoints

#### POST /api/payment/create-order
**Description**: Create Razorpay order for creator registration  
**Auth**: Required  
**Response**:
```json
{
  "success": true,
  "orderId": "order_xyz123",
  "amount": 50000,
  "currency": "INR",
  "keyId": "rzp_test_..."
}
```

#### POST /api/payment/verify
**Description**: Verify payment signature  
**Auth**: Required  
**Request Body**:
```json
{
  "razorpay_order_id": "order_xyz123",
  "razorpay_payment_id": "pay_abc456",
  "razorpay_signature": "signature_hash"
}
```

---

## 🔄 Key Workflows

### Student Registration Flow
1. Student fills registration form
2. POST `/api/auth/register` with user details
3. System creates pending registration record
4. 6-digit OTP generated and sent via email
5. Student enters OTP on verification page
6. POST `/api/auth/verify-otp` with email and OTP
7. System validates OTP (10-minute expiry)
8. User account created with STUDENT role
9. Redirect to login page

### Creator Registration Flow (Paid)
1. Creator fills registration form
2. POST `/api/creator/register/initiate` with details
3. Email OTP sent for verification
4. Creator verifies email with OTP
5. POST `/api/payment/create-order` creates Razorpay order
6. Razorpay payment modal opens (₹500)
7. Creator completes payment
8. POST `/api/payment/verify` validates payment signature
9. Account created only after successful payment
10. TEST_CREATOR role assigned
11. Redirect to creator dashboard

### Exam Creation Flow
1. Creator logs in
2. Navigate to "Create Exam" page
3. Fill exam details (name, duration, marks, etc.)
4. POST `/api/exams` creates exam (unpublished)
5. Add questions one by one or from question bank
6. POST `/api/questions/exam/{examId}` for each question
7. Optional: Set test password
8. Optional: Enable whitelist and add student emails
9. PUT `/api/exams/{examId}/publish` to publish
10. Email notifications sent to all students

### Test Taking Flow
1. Student logs in and views available exams
2. GET `/api/exams/published` fetches exam list
3. Student clicks "Start Exam"
4. System checks:
   - Is exam published?
   - Is password required? → Verify password
   - Is whitelist enabled? → Check student email
5. If all checks pass, exam starts
6. Timer begins countdown
7. Student answers questions
8. POST `/api/results/exam/{examId}/submit` on completion
9. System calculates score automatically
10. Result displayed immediately

---

## 📧 Email Notifications

### Email Service Features
- **Provider**: Gmail SMTP (smtp.gmail.com:587)
- **Async Processing**: @Async annotation for non-blocking
- **Templates**: HTML email templates stored in database
- **Placeholders**: Dynamic content replacement

### Email Types
1. **Registration OTP**: 6-digit code for email verification
2. **Test Invitation**: Sent to whitelisted students
3. **Exam Published**: Notification to all students
4. **Result Notification**: Sent after exam submission
5. **Password Reset**: (Future feature)

---

## 💳 Payment Integration

### Razorpay Configuration
- **Amount**: ₹500 (50000 paise)
- **Currency**: INR
- **Mode**: Test/Production
- **Verification**: HMAC SHA256 signature

### Payment Flow
1. Create order: `razorpay.orders.create()`
2. Open payment modal with order ID
3. User completes payment
4. Razorpay returns: order_id, payment_id, signature
5. Server verifies signature:
   ```
   generated_signature = hmac_sha256(order_id + "|" + payment_id, secret)
   if generated_signature == razorpay_signature: SUCCESS
   ```
6. Update payment status to SUCCESS
7. Create subscription record
8. Activate creator account

---

## 🎨 Frontend Pages

### Public Pages
- `/` - Landing page
- `/login` - Login page
- `/register-student` - Student registration
- `/register-creator` - Creator registration
- `/verify-email` - Email OTP verification

### Student Pages
- `/student/dashboard` - Student dashboard
- `/exams` - Available exams list
- `/practice` - Practice mode
- `/my-results` - Result history

### Creator Pages
- `/creator/dashboard` - Creator dashboard
- `/create-exam` - Create new exam
- `/creator/my-exams` - Manage exams
- `/send-invitations` - Whitelist students
- `/view-invitations` - View invited students

### Admin Pages
- `/admin/dashboard` - Admin dashboard
- `/admin/users` - User management
- `/admin/exams` - All exams

---

## ⚙️ Configuration

### application.properties
```properties
# Server
server.port=9999

# Database
spring.datasource.url=jdbc:mysql://localhost:3306/online_exam_db
spring.datasource.username=root
spring.datasource.password=root

# JPA
spring.jpa.hibernate.ddl-auto=none
spring.jpa.show-sql=false

# JWT
app.jwt.secret=OnlineExamSystemSecretKeyForJWTTokenGenerationAndValidation2024SecureKeyForHS512Algorithm
app.jwt.expiration=86400000

# Email
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=satghareatharv@gmail.com
spring.mail.password=kvfjrklzfmnnizji

# Razorpay
razorpay.key.id=rzp_test_your_key_id
razorpay.key.secret=your_razorpay_secret
razorpay.subscription.amount=500
```

---

## 🚀 Running the Application

### Prerequisites
1. Java 17 or higher
2. MySQL 8.0+ running on port 3306
3. Maven 3.8+

### Steps
1. **Create Database**:
   ```sql
   CREATE DATABASE online_exam_db;
   ```

2. **Update Configuration**:
   Edit `src/main/resources/application.properties`

3. **Build Project**:
   ```bash
   mvn clean install
   ```

4. **Run Application**:
   ```bash
   mvn spring-boot:run
   ```

5. **Access Application**:
   ```
   http://localhost:9999
   ```

### Default Admin Credentials
- Username: `admin`
- Password: `admin123`

---

## 📈 Key Features Summary

### ✅ Implemented Features
- JWT-based authentication
- Role-based access control (3 roles)
- Email verification with OTP
- Razorpay payment integration
- Exam creation and management
- Question bank system
- Practice mode
- Test password protection
- Student whitelisting
- Automatic result calculation
- Email notifications
- Batch management
- Test invitations
- Real-time timer
- Responsive UI

### 🔜 Future Enhancements
- AI-powered question generation
- Proctoring system (webcam monitoring)
- Mobile app (React Native)
- Advanced analytics dashboard
- Certificate generation
- Multi-language support
- File upload questions
- Code evaluation for programming tests

---

## 🐛 Common Issues & Solutions

### Issue 1: Port Already in Use
**Solution**: Change port in application.properties
```properties
server.port=8080
```

### Issue 2: Database Connection Failed
**Solution**: Verify MySQL is running and credentials are correct

### Issue 3: Email Not Sending
**Solution**: Enable "Less secure app access" in Gmail or use App Password

### Issue 4: JWT Token Expired
**Solution**: Token validity is 24 hours. Login again to get new token.

---

## 📝 Development Notes

### Code Style
- Use Lombok annotations (@Data, @Builder, @NoArgsConstructor)
- Follow Spring Boot conventions
- Use DTOs for API responses
- Implement service layer for business logic
- Use @Transactional for database operations

### Testing
- Unit tests for service layer
- Integration tests for controllers
- Manual testing for payment flow

### Git Workflow
```bash
git checkout -b feature/new-feature
git commit -m "Add new feature"
git push origin feature/new-feature
# Create Pull Request
```

---

**Project Status**: Production Ready ✅  
**Last Updated**: February 2024  
**Total Files**: 100+  
**Lines of Code**: ~15,000+
