# Online Exam System - Complete Architecture

## System Overview

A role-based online examination platform with two distinct user roles:
1. **Students** - Free registration, can practice and take tests
2. **Creators** - Paid registration (₹500), can create and manage tests

---

## Database Schema

### Core Tables

#### 1. roles
```sql
- role_id (PK)
- role_name (ADMIN, TEST_CREATOR, STUDENT)
```

#### 2. users
```sql
- user_id (PK)
- username (unique)
- email (unique)
- password (bcrypt encrypted)
- first_name
- last_name
- role_id (FK -> roles)
- is_active
- email_verified
- created_at
```

#### 3. exams
```sql
- exam_id (PK)
- exam_name
- description
- subject
- total_questions
- duration_minutes
- total_marks
- passing_percentage
- test_password (encrypted, optional)
- is_practice_mode (boolean)
- requires_whitelist (boolean)
- created_by (FK -> users)
- is_published
- is_active
- start_date
- end_date
- created_at
- updated_at
```

#### 4. questions
```sql
- question_id (PK)
- exam_id (FK -> exams)
- question_text
- option_a
- option_b
- option_c
- option_d
- correct_answer
- marks
- difficulty_level
- created_at
```

#### 5. student_invitations (Whitelist)
```sql
- invitation_id (PK)
- exam_id (FK -> exams)
- student_email
- test_password
- status (PENDING, ACCEPTED, REJECTED)
- invited_by (FK -> users)
- accepted_at
- created_at
- updated_at
```

#### 6. results
```sql
- result_id (PK)
- exam_id (FK -> exams)
- student_id (FK -> users)
- obtained_marks
- total_marks
- percentage
- status (PASS/FAIL)
- time_taken
- submitted_at
```

#### 7. payments
```sql
- id (PK)
- user_id (FK -> users)
- razorpay_order_id
- razorpay_payment_id
- razorpay_signature
- amount
- currency
- status (CREATED, SUCCESS, FAILED)
- created_at
- paid_at
```

#### 8. pending_registrations (Student)
```sql
- id (PK)
- username (unique)
- email (unique)
- password (encrypted)
- first_name
- last_name
- email_otp
- email_verified
- phone_verified
- created_at
- expires_at
```

#### 9. pending_creator_registrations
```sql
- id (PK)
- username (unique)
- email (unique)
- password (encrypted)
- first_name
- last_name
- email_otp
- email_verified
- payment_completed
- razorpay_order_id
- created_at
- expires_at
```

---

## Authentication & Authorization

### JWT-Based Authentication
- Token validity: 24 hours
- Token contains: userId, username, email, role
- Stored in localStorage on client side
- Sent in Authorization header: `Bearer <token>`

### Role-Based Access Control (RBAC)

#### Student Permissions
- ✅ Register for free
- ✅ Take practice tests
- ✅ Take tests with password
- ✅ Take tests if whitelisted
- ✅ View own results
- ❌ Create/edit/delete tests
- ❌ View other students' results

#### Creator Permissions
- ✅ Create tests
- ✅ Edit own tests
- ✅ Delete own tests
- ✅ Set test password
- ✅ Whitelist student emails
- ✅ View all students who took their tests
- ✅ View individual student results
- ❌ Take tests as student
- ❌ Edit other creators' tests

#### Admin Permissions
- ✅ All Creator permissions
- ✅ Manage all users
- ✅ View all tests and results
- ✅ System configuration

---

## Registration Flows

### Student Registration (Free)
1. Student fills registration form
2. System validates data
3. Email OTP sent
4. Student verifies email
5. Account created immediately
6. Redirect to login

**Endpoints:**
- POST `/api/registration/initiate`
- POST `/api/registration/verify-email`

### Creator Registration (Paid - ₹500)
1. Creator fills registration form
2. System validates data
3. Email OTP sent
4. Creator verifies email
5. Razorpay payment order created
6. Payment gateway opens
7. Creator completes payment
8. System verifies payment signature
9. Account created only after successful payment
10. Redirect to login

**Endpoints:**
- POST `/api/creator/register/initiate`
- POST `/api/creator/register/verify-email`
- POST `/api/creator/register/verify-payment`

**Payment Integration:**
- Provider: Razorpay
- Amount: ₹500 (50000 paise)
- Currency: INR
- Verification: HMAC SHA256 signature

---

## Test Access Control

### Access Rules

#### Practice Mode Tests
- No password required
- No whitelist required
- Anyone can access
- Results not tracked

#### Password-Protected Tests
- Student must enter correct password
- Password stored encrypted (bcrypt)
- Can be combined with whitelist

#### Whitelist-Only Tests
- Only invited students can access
- Creator adds student emails
- System checks email before allowing access

#### Combined Protection
- Password + Whitelist
- Student must be whitelisted AND provide password

### Access Check Flow
```
1. Student clicks "Start Test"
2. System checks if test is published
3. If practice mode → Allow access
4. If password required → Verify password
5. If whitelist required → Check student email in invitations
6. If all checks pass → Allow test start
7. Otherwise → Show error message
```

---

## API Endpoints

### Authentication
```
POST /api/auth/login
POST /api/auth/register (Student)
POST /api/auth/validate
```

### Creator Registration
```
POST /api/creator/register/initiate
POST /api/creator/register/verify-email
POST /api/creator/register/verify-payment
```

### Exams (Creator Only)
```
POST /api/exams - Create exam
PUT /api/exams/{id} - Update exam
DELETE /api/exams/{id} - Delete exam
PUT /api/exams/{id}/publish - Publish exam
GET /api/exams/my-exams - Get creator's exams
```

### Student Invitations (Creator Only)
```
POST /api/invitations/exam/{examId}/invite - Add student to whitelist
GET /api/invitations/exam/{examId} - Get whitelisted students
DELETE /api/invitations/{id} - Remove student from whitelist
```

### Test Taking (Student Only)
```
GET /api/exams/available - Get accessible tests
POST /api/exams/{id}/start - Start test (with password if required)
POST /api/exams/{id}/submit - Submit answers
GET /api/results/my-results - Get own results
```

### Results (Creator Only)
```
GET /api/results/exam/{examId}/students - Get all students who took test
GET /api/results/exam/{examId}/student/{studentId} - Get specific student result
```

---

## Security Best Practices

### Password Security
- Bcrypt encryption (strength: 10)
- Minimum 8 characters
- Password confirmation required

### JWT Security
- Secret key: 512-bit
- Token expiration: 24 hours
- Refresh token not implemented (can be added)

### Payment Security
- Razorpay signature verification
- HMAC SHA256 validation
- Payment status tracking
- No account creation without successful payment

### API Security
- CORS enabled for frontend domain
- JWT validation on protected endpoints
- Role-based authorization
- Input validation and sanitization

### Database Security
- Prepared statements (JPA)
- SQL injection prevention
- Encrypted passwords
- Secure connection (SSL recommended)

---

## Frontend Pages

### Public Pages
- `/` - Home page
- `/login` - Login page
- `/register` - Student registration
- `/register-creator` - Creator registration

### Student Pages
- `/exams` - Available tests
- `/practice` - Practice tests
- `/my-results` - Student results dashboard

### Creator Pages
- `/creator/dashboard` - Creator dashboard
- `/creator/create-exam` - Create new test
- `/creator/my-exams` - Manage tests
- `/creator/exam/{id}/invitations` - Manage whitelist
- `/creator/exam/{id}/results` - View student results

### Admin Pages
- `/admin/dashboard` - Admin dashboard
- `/admin/users` - User management
- `/admin/exams` - All exams

---

## Scalability Considerations

### Database
- Indexed columns: email, username, exam_id, student_id
- Connection pooling configured
- Query optimization with JPA

### Caching (Future Enhancement)
- Redis for session management
- Cache frequently accessed exams
- Cache user permissions

### Load Balancing (Future Enhancement)
- Multiple application instances
- Nginx reverse proxy
- Session persistence

### File Storage (Future Enhancement)
- AWS S3 for question images
- CDN for static assets

---

## Deployment

### Local Development
```bash
# Database
mysql -u root -p
CREATE DATABASE online_exam_db;

# Application
mvn clean install
mvn spring-boot:run
```

### Production (AWS Example)
- EC2 instance for application
- RDS for MySQL database
- S3 for file storage
- CloudFront for CDN
- Route 53 for DNS
- SSL certificate (Let's Encrypt)

---

## Configuration

### application.properties
```properties
# Database
spring.datasource.url=jdbc:mysql://localhost:3306/online_exam_db
spring.datasource.username=root
spring.datasource.password=your_password

# JWT
app.jwt.secret=your_secret_key
app.jwt.expiration=86400000

# Razorpay
razorpay.key.id=your_key_id
razorpay.key.secret=your_key_secret

# Email
spring.mail.host=smtp.gmail.com
spring.mail.username=your_email
spring.mail.password=your_app_password
```

---

## Testing

### Unit Tests
- Service layer tests
- Repository tests
- JWT token tests

### Integration Tests
- API endpoint tests
- Payment flow tests
- Authentication tests

### Manual Testing
- Student registration flow
- Creator registration with payment
- Test creation and publishing
- Whitelist management
- Test taking with password
- Result viewing

---

## Future Enhancements

1. **Analytics Dashboard**
   - Test performance metrics
   - Student progress tracking
   - Question difficulty analysis

2. **Advanced Question Types**
   - Multiple correct answers
   - Fill in the blanks
   - Code evaluation

3. **Mobile App**
   - React Native app
   - Push notifications

4. **Proctoring**
   - Webcam monitoring
   - Screen recording
   - Browser lockdown

5. **Certificates**
   - Auto-generated certificates
   - PDF download
   - Email delivery

---

## Support & Maintenance

### Monitoring
- Application logs
- Error tracking
- Performance metrics

### Backup
- Daily database backups
- Transaction logs
- Disaster recovery plan

### Updates
- Security patches
- Feature updates
- Bug fixes

---

**Version:** 2.0.0  
**Last Updated:** February 2024  
**Status:** Production Ready ✅
