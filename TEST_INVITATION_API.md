# Test Invitation System - API Documentation

## Overview
Complete test invitation system with email notifications, token-based access control, and time-window validation.

---

## Database Setup

Run the schema:
```bash
mysql -u root -p online_exam_db < src/main/resources/database/test_invitation_schema.sql
```

---

## API Endpoints

### 1. Send Test Invitations (Bulk)

**Endpoint:** `POST /api/invitations/send`

**Authorization:** Admin or Test Creator

**Request Body:**
```json
{
  "examId": 1,
  "candidates": [
    {
      "email": "candidate1@example.com",
      "name": "John Doe"
    },
    {
      "email": "candidate2@example.com",
      "name": "Jane Smith"
    }
  ]
}
```

**Response:**
```json
{
  "success": true,
  "message": "Sent 2/2 invitations successfully",
  "data": [
    {
      "invitationId": 1,
      "examId": 1,
      "examTitle": "Java Programming Test",
      "candidateEmail": "candidate1@example.com",
      "candidateName": "John Doe",
      "accessToken": "abc123xyz...",
      "invitationStatus": "SENT",
      "sentAt": "2024-02-13T10:30:00",
      "expiresAt": "2024-02-20T18:00:00",
      "testLink": "/exam/access/abc123xyz..."
    }
  ]
}
```

**cURL Example:**
```bash
curl -X POST http://localhost:8081/api/invitations/send \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "examId": 1,
    "candidates": [
      {"email": "test@example.com", "name": "Test User"}
    ]
  }'
```

---

### 2. Get Invitations by Exam

**Endpoint:** `GET /api/invitations/exam/{examId}`

**Authorization:** Admin or Test Creator

**Response:**
```json
{
  "success": true,
  "message": "Invitations retrieved successfully",
  "data": [
    {
      "invitationId": 1,
      "examId": 1,
      "examTitle": "Java Programming Test",
      "candidateEmail": "candidate1@example.com",
      "candidateName": "John Doe",
      "accessToken": "abc123xyz...",
      "invitationStatus": "ACCEPTED",
      "sentAt": "2024-02-13T10:30:00",
      "expiresAt": "2024-02-20T18:00:00",
      "testLink": "/exam/access/abc123xyz..."
    }
  ]
}
```

---

### 3. Validate Access Token

**Endpoint:** `GET /api/invitations/validate/{token}`

**Authorization:** Public (No auth required)

**Success Response:**
```json
{
  "success": true,
  "message": "Access token is valid"
}
```

**Error Response:**
```json
{
  "success": false,
  "message": "Test window has closed"
}
```

---

### 4. Revoke Invitation

**Endpoint:** `DELETE /api/invitations/{invitationId}`

**Authorization:** Admin or Test Creator

**Response:**
```json
{
  "success": true,
  "message": "Invitation revoked successfully"
}
```

---

## Email Template

The system uses HTML email templates with dynamic placeholders:

**Placeholders:**
- `{{candidate_name}}` - Candidate's full name
- `{{test_title}}` - Exam title
- `{{language}}` - Test language/subject
- `{{duration}}` - Duration in minutes
- `{{start_time}}` - Formatted start date/time
- `{{end_time}}` - Formatted end date/time
- `{{test_link}}` - Unique access link

**Email Preview:**

```
Subject: You are invited to take: Java Programming Test

Dear John Doe,

You have been invited to take the following test:

Java Programming Test
Language: Java
Duration: 60 minutes
Start Time: 13 Feb 2024, 10:00 AM
End Time: 20 Feb 2024, 06:00 PM

⚠️ Important: You must complete the test within the scheduled time window.

[Start Test Button]

Instructions:
• Click the button above to access the test
• Ensure stable internet connection
• Complete the test in one sitting
• Do not refresh or close the browser during the test

Good luck!
```

---

## Access Control Flow

### 1. Token Generation
```
Admin creates test → Selects candidates → System generates unique tokens
→ Tokens stored in database → Emails sent with access links
```

### 2. Token Validation
```
Candidate clicks link → System validates token → Checks time window
→ Grants/Denies access → Marks invitation as ACCEPTED
```

### 3. Time Window Validation
```java
// Pseudo-code
if (currentTime < startTime) {
    return "Test has not started yet";
}
if (currentTime > endTime) {
    return "Test window has closed";
}
if (token.expired) {
    return "Invitation has expired";
}
// Allow access
```

---

## Security Features

1. **Unique Access Tokens**
   - 32-byte secure random tokens
   - Base64 URL-encoded
   - One-time use tracking

2. **Time-Based Access Control**
   - Start time validation
   - End time validation
   - Automatic expiration

3. **Status Tracking**
   - PENDING: Created but not sent
   - SENT: Email delivered
   - ACCEPTED: Candidate accessed test
   - EXPIRED: Past end time
   - REVOKED: Manually cancelled

4. **Email Verification**
   - Unique token per candidate
   - Cannot be shared or reused
   - Tracked access attempts

---

## Scheduled Tasks

### Auto-Expire Invitations
Runs every hour to mark expired invitations:

```java
@Scheduled(cron = "0 0 * * * *")
public void expireOldInvitations()
```

---

## Configuration

### Email Settings (application.properties)
```properties
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=your-email@gmail.com
spring.mail.password=your-app-password
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true

app.base-url=http://localhost:8081
```

### Gmail App Password Setup
1. Enable 2-Factor Authentication
2. Go to: https://myaccount.google.com/apppasswords
3. Generate app password
4. Use in `spring.mail.password`

---

## Testing

### 1. Create Test with Time Window
```sql
INSERT INTO exams (exam_name, total_questions, total_marks, duration_minutes, 
                   start_date, end_date, created_by, is_published)
VALUES ('Sample Test', 10, 100, 60, 
        '2024-02-13 10:00:00', '2024-02-20 18:00:00', 1, TRUE);
```

### 2. Send Invitation
```bash
curl -X POST http://localhost:8081/api/invitations/send \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "examId": 1,
    "candidates": [
      {"email": "test@example.com", "name": "Test User"}
    ]
  }'
```

### 3. Access Test
```
http://localhost:8081/exam/access/{ACCESS_TOKEN}
```

---

## Error Handling

| Error | Message | HTTP Status |
|-------|---------|-------------|
| Invalid Token | "Invalid access token" | 403 |
| Expired | "Invitation has expired" | 403 |
| Too Early | "Test has not started yet" | 403 |
| Too Late | "Test window has closed" | 403 |
| Already Sent | "Invitation already sent" | 400 |
| Exam Not Found | "Exam not found" | 404 |

---

## Database Schema

### test_invitations
```sql
invitation_id (PK)
exam_id (FK → exams)
candidate_email
candidate_name
access_token (UNIQUE)
invitation_status (ENUM)
sent_at
accessed_at
expires_at
created_at
updated_at
```

### email_templates
```sql
template_id (PK)
template_name (UNIQUE)
subject
body (TEXT)
template_type (ENUM)
is_active
created_at
updated_at
```

---

## Production Checklist

- [ ] Configure production email server
- [ ] Set secure base URL (HTTPS)
- [ ] Enable SSL/TLS for email
- [ ] Set up monitoring for failed emails
- [ ] Configure rate limiting
- [ ] Add email delivery tracking
- [ ] Set up backup email service
- [ ] Enable audit logging
- [ ] Configure retry mechanism
- [ ] Add email queue system

---

## Support

For issues or questions:
- Check logs: `app.log`
- Email service status: Check SMTP connection
- Database: Verify schema is applied
- Token validation: Check time zones

---

**Version:** 1.0.0  
**Last Updated:** February 2024  
**Status:** Production Ready ✅
