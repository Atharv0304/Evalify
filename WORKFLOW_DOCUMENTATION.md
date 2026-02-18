# Test Invitation System - Complete Workflow

## 📋 System Architecture

```
Admin/Creator → API Request → Controller → Service → Repository → Database
                                    ↓
                              Email Service → SMTP → Candidate Email
                                    ↓
Candidate → Access Link → Token Filter → Validation → Exam Access
```

---

## 🔄 Complete Workflow

### **1. Admin Creates Test & Sends Invitations**

```
Step 1: Admin logs in
POST /api/auth/login or /api/creator/login
→ Returns JWT token

Step 2: Admin creates exam with time window
Exam must have:
- start_date (when test becomes available)
- end_date (when test expires)

Step 3: Admin sends invitations
POST /api/invitations/send
Headers: Authorization: Bearer <JWT_TOKEN>
Body: {
  "examId": 1,
  "candidates": [
    {"email": "student1@example.com", "name": "John Doe"},
    {"email": "student2@example.com", "name": "Jane Smith"}
  ]
}

↓ TestInvitationController receives request
↓ Validates JWT token (Spring Security)
↓ Checks user has ADMIN or TEST_CREATOR role
↓ Calls TestInvitationService.sendBulkInvitations()
```

### **2. Service Layer Processing**

```java
TestInvitationService.sendBulkInvitations():
  1. Fetch exam from database
  2. Validate exam has start_date and end_date
  3. For each candidate:
     a. Check if invitation already exists
     b. Generate unique 32-byte access token
     c. Create TestInvitation record:
        - examId
        - candidateEmail
        - candidateName
        - accessToken (unique)
        - expiresAt = exam.endDate
        - status = PENDING
     d. Save to database
     e. Call EmailService.sendTestInvitation() (async)
     f. Update status to SENT
  4. Return list of invitation responses
```

### **3. Email Sending (Async)**

```java
EmailService.sendTestInvitation():
  1. Fetch email template from database
  2. Build placeholders map:
     - candidate_name
     - test_title
     - language
     - duration
     - start_time (formatted)
     - end_time (formatted)
     - test_link = baseUrl + "/exam/access/" + accessToken
  3. Replace placeholders in template
  4. Send HTML email via JavaMailSender
  5. Log success/failure
```

**Email Template:**
```html
Subject: You are invited to take: {{test_title}}

Dear {{candidate_name}},

Test: {{test_title}}
Language: {{language}}
Duration: {{duration}} minutes
Start: {{start_time}}
End: {{end_time}}

[Start Test Button] → {{test_link}}

⚠️ Access only valid between start and end time
```

### **4. Candidate Receives Email**

```
Candidate clicks: http://localhost:8081/exam/access/abc123xyz...
                                                    ↑
                                              Access Token
```

### **5. Token Validation Flow**

```
Request: GET /exam/access/{token}
↓
TestAccessTokenFilter.doFilterInternal():
  1. Extract token from URL path
  2. Call TestInvitationService.validateAccessToken(token)
  3. Validation checks:
     ✓ Token exists in database
     ✓ Current time >= exam.startDate
     ✓ Current time <= exam.endDate
     ✓ Invitation not expired
     ✓ Invitation not revoked
  4. If valid:
     - Mark invitation as ACCEPTED
     - Set accessedAt timestamp
     - Store invitation in request attributes
     - Allow access
  5. If invalid:
     - Return 403 Forbidden with error message
```

**Validation Logic:**
```java
validateAccessToken(token):
  invitation = findByAccessToken(token)
  if (!invitation) throw "Invalid token"
  
  now = LocalDateTime.now()
  
  if (now > invitation.expiresAt)
    throw "Invitation expired"
  
  if (now < exam.startDate)
    throw "Test not started yet. Wait until: " + startDate
  
  if (now > exam.endDate)
    throw "Test window closed"
  
  if (invitation.status == REVOKED)
    throw "Invitation revoked"
  
  // Mark as accessed
  invitation.accessedAt = now
  invitation.status = ACCEPTED
  save(invitation)
  
  return invitation
```

### **6. Exam Access Granted**

```
Candidate can now:
- View exam questions
- Submit answers
- See timer countdown
- Complete test within time window
```

---

## 🗄️ Database Flow

### **Tables Used:**

**1. exams**
```sql
exam_id, exam_name, start_date, end_date, duration_minutes, created_by
```

**2. test_invitations**
```sql
invitation_id, exam_id, candidate_email, candidate_name, 
access_token (UNIQUE), invitation_status, sent_at, accessed_at, 
expires_at, created_at
```

**3. email_templates**
```sql
template_id, template_name, subject, body, template_type, is_active
```

### **Status Transitions:**

```
PENDING → SENT → ACCEPTED
   ↓        ↓        ↓
EXPIRED  EXPIRED  EXPIRED
   ↓        ↓
REVOKED  REVOKED
```

---

## ⏰ Scheduled Tasks

### **Auto-Expire Invitations**
```java
@Scheduled(cron = "0 0 * * * *") // Every hour
InvitationScheduler.expireOldInvitations():
  1. Find all invitations with:
     - status = SENT or PENDING
     - expiresAt < now
  2. Update status to EXPIRED
  3. Save to database
```

---

## 🔒 Security Features

### **1. Token Security**
- 32-byte secure random generation
- Base64 URL-encoded
- Unique per candidate per exam
- Cannot be guessed or brute-forced

### **2. Time-Based Access Control**
```
Access Denied if:
- currentTime < startDate (too early)
- currentTime > endDate (too late)
- invitation.expiresAt < currentTime (expired)
- invitation.status == REVOKED (cancelled)
```

### **3. Role-Based Access**
```
Send Invitations: ADMIN or TEST_CREATOR only
Validate Token: Public (no auth required)
Revoke Invitation: ADMIN or TEST_CREATOR only
```

---

## 📊 API Endpoints Summary

| Endpoint | Method | Auth | Purpose |
|----------|--------|------|---------|
| `/api/invitations/send` | POST | JWT | Send bulk invitations |
| `/api/invitations/exam/{examId}` | GET | JWT | List exam invitations |
| `/api/invitations/{id}` | DELETE | JWT | Revoke invitation |
| `/api/invitations/validate/{token}` | GET | Public | Validate access token |
| `/exam/access/{token}` | GET | Public | Access exam via token |

---

## 🧪 Testing Workflow

### **Test Case 1: Successful Invitation**
```bash
# 1. Login
curl -X POST http://localhost:8081/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'
# Response: {"token":"eyJhbGc..."}

# 2. Send invitation
curl -X POST http://localhost:8081/api/invitations/send \
  -H "Authorization: Bearer eyJhbGc..." \
  -H "Content-Type: application/json" \
  -d '{
    "examId": 1,
    "candidates": [
      {"email": "test@example.com", "name": "Test User"}
    ]
  }'
# Response: {"success":true, "data":[{"accessToken":"abc123..."}]}

# 3. Validate token
curl http://localhost:8081/api/invitations/validate/abc123...
# Response: {"success":true, "message":"Access token is valid"}

# 4. Access exam
curl http://localhost:8081/exam/access/abc123...
# Response: Exam page or redirect
```

### **Test Case 2: Time Window Validation**
```sql
-- Set exam in future
UPDATE exams SET 
  start_date = '2025-01-01 10:00:00',
  end_date = '2025-01-10 18:00:00'
WHERE exam_id = 1;

-- Try to access now
curl http://localhost:8081/exam/access/abc123...
-- Response: {"success":false, "message":"Test has not started yet"}
```

### **Test Case 3: Expired Invitation**
```sql
-- Set exam in past
UPDATE exams SET 
  start_date = '2023-01-01 10:00:00',
  end_date = '2023-01-10 18:00:00'
WHERE exam_id = 1;

-- Try to access
curl http://localhost:8081/exam/access/abc123...
-- Response: {"success":false, "message":"Test window has closed"}
```

---

## 📈 Monitoring & Logs

### **Key Log Points:**
```
INFO: Test invitation email sent to: test@example.com
INFO: Valid test access token for exam: 1 by: test@example.com
ERROR: Invalid test access token: Invitation has expired
INFO: Running scheduled task: Expire old invitations
INFO: Expired 5 invitations
```

### **Database Queries for Monitoring:**
```sql
-- Check invitation status
SELECT invitation_status, COUNT(*) 
FROM test_invitations 
GROUP BY invitation_status;

-- Find expired invitations
SELECT * FROM test_invitations 
WHERE expires_at < NOW() AND invitation_status != 'EXPIRED';

-- Check email delivery
SELECT candidate_email, sent_at, invitation_status 
FROM test_invitations 
WHERE exam_id = 1;
```

---

## ✅ Verification Checklist

- [x] Database schema created
- [x] Entities mapped correctly
- [x] Repositories functional
- [x] Service layer implements business logic
- [x] Email service sends HTML emails
- [x] Token generation is secure
- [x] Token validation checks time windows
- [x] API endpoints secured with JWT
- [x] Filter intercepts access requests
- [x] Scheduler expires old invitations
- [x] Async email sending enabled
- [x] Error handling implemented
- [x] Logging configured

---

## 🚀 Production Deployment

### **Environment Variables:**
```properties
spring.mail.host=smtp.gmail.com
spring.mail.username=your-email@gmail.com
spring.mail.password=your-app-password
app.base-url=https://yourdomain.com
```

### **Security Hardening:**
- Use HTTPS for all endpoints
- Rotate JWT secrets regularly
- Enable rate limiting on invitation API
- Monitor failed email deliveries
- Set up email queue for reliability
- Add CAPTCHA for public endpoints
- Enable audit logging

---

**Status: ✅ All workflows verified and operational**
