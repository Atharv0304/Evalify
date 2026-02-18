# Creator Registration & Login API Documentation

## Overview
This document describes the Creator (Examiner) registration and login system with email verification.

## Features
- ✅ Creator registration with email verification
- ✅ Secure password hashing (BCrypt)
- ✅ JWT-based authentication
- ✅ Email verification with 24-hour token expiry
- ✅ Role-based access control (CREATOR role)
- ✅ Prevents unverified users from logging in

---

## API Endpoints

### 1. Creator Registration

**Endpoint:** `POST /api/creator/register`

**Description:** Register a new creator account. Sends verification email.

**Request Body:**
```json
{
  "name": "John Doe",
  "email": "john@example.com",
  "password": "password123"
}
```

**Success Response (200 OK):**
```json
{
  "success": true,
  "message": "Registration successful! Please check your email to verify your account."
}
```

**Error Responses:**

**400 Bad Request - Email already exists:**
```json
{
  "success": false,
  "message": "Email already registered"
}
```

**400 Bad Request - Validation error:**
```json
{
  "success": false,
  "message": "Password must be at least 6 characters"
}
```

---

### 2. Email Verification

**Endpoint:** `GET /api/creator/verify?token={verification_token}`

**Description:** Verify creator email using the token sent via email.

**Query Parameters:**
- `token` (required): Verification token from email

**Success Response (200 OK):**
```json
{
  "success": true,
  "message": "Account created successfully as Creator. Please login."
}
```

**Error Responses:**

**400 Bad Request - Invalid token:**
```json
{
  "success": false,
  "message": "Invalid verification token"
}
```

**400 Bad Request - Expired token:**
```json
{
  "success": false,
  "message": "Verification token has expired"
}
```

**200 OK - Already verified:**
```json
{
  "success": true,
  "message": "Email already verified. Please login."
}
```

---

### 3. Creator Login

**Endpoint:** `POST /api/creator/login`

**Description:** Login with verified creator account. Returns JWT token.

**Request Body:**
```json
{
  "email": "john@example.com",
  "password": "password123"
}
```

**Success Response (200 OK):**
```json
{
  "id": 1,
  "name": "John Doe",
  "email": "john@example.com",
  "role": "CREATOR",
  "isVerified": true,
  "token": "eyJhbGciOiJIUzUxMiJ9.eyJzdWIiOiJqb2huQGV4YW1wbGUuY29tIiwiZW1haWwiOiJqb2huQGV4YW1wbGUuY29tIiwicm9sZSI6IkNSRUFUT1IiLCJpYXQiOjE3MDk1NjIwMDAsImV4cCI6MTcwOTY0ODQwMH0.xxx"
}
```

**Error Responses:**

**401 Unauthorized - Invalid credentials:**
```json
{
  "success": false,
  "message": "Invalid email or password"
}
```

**401 Unauthorized - Email not verified:**
```json
{
  "success": false,
  "message": "Please verify your email before login."
}
```

---

## Database Schema

### Table: `creators`

```sql
CREATE TABLE creators (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'CREATOR',
    is_verified BOOLEAN NOT NULL DEFAULT FALSE,
    verification_token VARCHAR(255) UNIQUE,
    token_expiry DATETIME,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_email (email),
    INDEX idx_verification_token (verification_token)
);
```

---

## Email Verification Flow

1. **Registration:**
   - Creator submits registration form
   - System validates input
   - Password is hashed using BCrypt
   - Unique verification token (UUID) is generated
   - Token expiry set to 24 hours
   - Creator saved with `is_verified = false`
   - Verification email sent

2. **Email Content:**
   ```
   Subject: Verify Your Creator Account - Online Exam System
   
   Welcome to Online Exam System!
   
   Please click the link below to verify your email and activate your Creator account:
   
   http://localhost:8081/api/creator/verify?token=abc123...
   
   This link will expire in 24 hours.
   
   If you didn't register for this account, please ignore this email.
   ```

3. **Verification:**
   - Creator clicks verification link
   - System validates token
   - Checks token expiry
   - Updates `is_verified = true`
   - Clears verification token
   - Shows success message

4. **Login:**
   - Creator enters email and password
   - System validates credentials
   - Checks if email is verified
   - Generates JWT token (valid 24 hours)
   - Returns user details with token

---

## JWT Token Structure

**Claims:**
- `sub`: Email address
- `email`: Email address
- `role`: "CREATOR"
- `iat`: Issued at timestamp
- `exp`: Expiration timestamp (24 hours)

**Usage:**
Include token in Authorization header for protected endpoints:
```
Authorization: Bearer {token}
```

---

## Security Features

1. **Password Security:**
   - BCrypt hashing with salt
   - Minimum 6 characters required
   - Never stored in plain text

2. **Email Verification:**
   - UUID-based tokens (cryptographically secure)
   - 24-hour expiry
   - One-time use (cleared after verification)

3. **Login Protection:**
   - Prevents unverified users from logging in
   - Generic error messages (no user enumeration)
   - JWT-based stateless authentication

4. **Role-Based Access:**
   - CREATOR role assigned automatically
   - Protected endpoints require valid JWT
   - Role checked on each request

---

## Installation & Setup

### 1. Run Database Schema
```bash
mysql -u root -p online_exam_db < src/main/resources/database/creator_schema.sql
```

### 2. Configure Email (application.properties)
```properties
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=your-email@gmail.com
spring.mail.password=your-app-password
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true

app.frontend.url=http://localhost:8081
```

### 3. Start Application
```bash
mvn spring-boot:run
```

---

## Testing Workflow

### Using cURL:

**1. Register Creator:**
```bash
curl -X POST http://localhost:8081/api/creator/register \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Test Creator",
    "email": "test@example.com",
    "password": "test123"
  }'
```

**2. Check Email & Click Verification Link**

**3. Verify Email (or use cURL):**
```bash
curl -X GET "http://localhost:8081/api/creator/verify?token=YOUR_TOKEN_HERE"
```

**4. Login:**
```bash
curl -X POST http://localhost:8081/api/creator/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "test@example.com",
    "password": "test123"
  }'
```

**5. Use JWT Token:**
```bash
curl -X GET http://localhost:8081/api/creator/protected-endpoint \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

---

## Error Handling

All errors return consistent format:
```json
{
  "success": false,
  "message": "Error description"
}
```

**Common Errors:**
- `Name is required`
- `Email is required`
- `Password must be at least 6 characters`
- `Email already registered`
- `Invalid verification token`
- `Verification token has expired`
- `Invalid email or password`
- `Please verify your email before login.`

---

## Files Created

### Entities:
- `Creator.java` - Creator entity with verification fields

### DTOs:
- `CreatorDTO.java` - Request/response DTOs

### Repositories:
- `CreatorRepository.java` - Database operations

### Services:
- `CreatorService.java` - Business logic

### Controllers:
- `CreatorController.java` - REST endpoints

### Database:
- `creator_schema.sql` - Database schema

---

## Next Steps

After successful login, creators can:
1. Create exams
2. Add questions
3. Manage student access
4. View results
5. Generate reports

---

## Support

For issues or questions:
- Check application logs
- Verify email configuration
- Ensure MySQL is running
- Check port 8081 is available

---

**Version:** 1.0.0  
**Last Updated:** February 2024  
**Status:** ✅ Production Ready
