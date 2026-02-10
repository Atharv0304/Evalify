# Enhanced Online Examination System - Implementation Plan

## 🎯 Converting Current System to Match Requirements

### Current Status: Java Spring Boot Application (70% Complete)
- ✅ JWT Authentication
- ✅ Three Roles (Admin, Test Creator, Student)
- ✅ MySQL Database
- ✅ Basic Exam System

---

## 🔄 Required Updates to Match New Requirements

### 1. RENAME & RESTRUCTURE ROLES
**Current → New:**
- STUDENT → PRACTICE_USER
- TEST_CREATOR → TEST_CREATOR (keep same)
- ADMIN → ADMIN (keep same)

### 2. ADD PRACTICE MODE FEATURES
- Language selection (English, Hindi, Spanish, etc.)
- Level selection (Beginner, Intermediate, Advanced)
- Question types:
  - MCQ ✅ (already exists)
  - Fill in the blanks (NEW)
  - Sentence correction (NEW)
  - Translation (NEW)

### 3. ADD EMAIL VERIFICATION
**Dependencies to Add:**
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-mail</artifactId>
</dependency>
```

**New Tables:**
- email_verification_tokens
- password_reset_tokens

### 4. ADD PAYMENT INTEGRATION (₹500 Subscription)
**Dependencies to Add:**
```xml
<dependency>
    <groupId>com.razorpay</groupId>
    <artifactId>razorpay-java</artifactId>
    <version>1.4.3</version>
</dependency>
```

**New Tables:**
- subscriptions
- payments

### 5. ENHANCED DASHBOARD
**For Practice Users:**
- Accuracy percentage
- Weak/strong areas
- Grammar score
- Vocabulary score
- Progress charts (use Chart.js)

**For Test Creators:**
- Test statistics
- Candidate management
- Revenue tracking

**For Admin:**
- Approval workflow
- Payment monitoring
- System analytics

### 6. INVITATION SYSTEM
**New Table:**
- candidate_invitations (email, test_id, status)

---

## 📋 Implementation Steps

### Phase 1: Database Updates (Week 1)
1. Add language field to questions table
2. Add level field (BEGINNER, INTERMEDIATE, ADVANCED)
3. Add question_type field (MCQ, FILL_BLANK, CORRECTION, TRANSLATION)
4. Create email_verification_tokens table
5. Create subscriptions table
6. Create payments table
7. Create candidate_invitations table

### Phase 2: Email Verification (Week 1)
1. Add Spring Mail dependency
2. Configure SMTP (Gmail)
3. Create email service
4. Add verification token generation
5. Create verification endpoints
6. Add email templates

### Phase 3: Payment Integration (Week 2)
1. Add Razorpay dependency
2. Create payment service
3. Add subscription endpoints
4. Create payment verification
5. Update test creator registration flow

### Phase 4: Practice Mode (Week 2-3)
1. Update frontend with language selection
2. Add level selection
3. Create new question types
4. Build practice dashboard
5. Add analytics calculation

### Phase 5: Enhanced Dashboards (Week 3-4)
1. Add Chart.js
2. Create analytics endpoints
3. Build practice user dashboard
4. Build test creator dashboard
5. Build admin dashboard

### Phase 6: Invitation System (Week 4)
1. Create invitation endpoints
2. Add email sending
3. Build invitation UI
4. Add access control

---

## 🗄️ New Database Schema

```sql
-- Add to existing users table
ALTER TABLE users ADD COLUMN language_preference VARCHAR(50);
ALTER TABLE users ADD COLUMN subscription_status VARCHAR(20);
ALTER TABLE users ADD COLUMN subscription_expiry DATETIME;

-- Add to existing questions table
ALTER TABLE questions ADD COLUMN language VARCHAR(50);
ALTER TABLE questions ADD COLUMN level ENUM('BEGINNER', 'INTERMEDIATE', 'ADVANCED');
ALTER TABLE questions ADD COLUMN question_type_new ENUM('MCQ', 'FILL_BLANK', 'CORRECTION', 'TRANSLATION');

-- New tables
CREATE TABLE email_verification_tokens (
    token_id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    token VARCHAR(255) NOT NULL,
    expires_at DATETIME NOT NULL,
    verified BOOLEAN DEFAULT FALSE,
    FOREIGN KEY (user_id) REFERENCES users(user_id)
);

CREATE TABLE subscriptions (
    subscription_id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    plan_name VARCHAR(100),
    amount DECIMAL(10,2),
    status ENUM('ACTIVE', 'EXPIRED', 'CANCELLED'),
    start_date DATETIME,
    end_date DATETIME,
    FOREIGN KEY (user_id) REFERENCES users(user_id)
);

CREATE TABLE payments (
    payment_id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    razorpay_order_id VARCHAR(255),
    razorpay_payment_id VARCHAR(255),
    amount DECIMAL(10,2),
    currency VARCHAR(10),
    status VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id)
);

CREATE TABLE candidate_invitations (
    invitation_id INT PRIMARY KEY AUTO_INCREMENT,
    test_id INT NOT NULL,
    email VARCHAR(255) NOT NULL,
    invited_by INT NOT NULL,
    status ENUM('PENDING', 'ACCEPTED', 'EXPIRED'),
    token VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (test_id) REFERENCES exams(exam_id),
    FOREIGN KEY (invited_by) REFERENCES users(user_id)
);

CREATE TABLE practice_analytics (
    analytics_id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    language VARCHAR(50),
    level VARCHAR(50),
    total_attempts INT DEFAULT 0,
    correct_answers INT DEFAULT 0,
    accuracy_percentage DECIMAL(5,2),
    weak_areas TEXT,
    strong_areas TEXT,
    last_updated TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id)
);
```

---

## 🔧 Configuration Updates

### application.properties additions:
```properties
# Email Configuration
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=your-email@gmail.com
spring.mail.password=your-app-password
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true

# Razorpay Configuration
razorpay.key.id=your_razorpay_key_id
razorpay.key.secret=your_razorpay_secret

# Frontend URL
app.frontend.url=http://localhost:8081
```

---

## 📦 New Dependencies to Add

```xml
<!-- Email -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-mail</artifactId>
</dependency>

<!-- Razorpay -->
<dependency>
    <groupId>com.razorpay</groupId>
    <artifactId>razorpay-java</artifactId>
    <version>1.4.3</version>
</dependency>

<!-- For PDF/Excel Reports -->
<dependency>
    <groupId>org.apache.poi</groupId>
    <artifactId>poi-ooxml</artifactId>
    <version>5.2.3</version>
</dependency>
```

---

## 🎨 Frontend Updates

### New Pages Needed:
1. practice-selection.html (language & level)
2. practice-dashboard.html (analytics)
3. subscription-payment.html
4. test-creator-dashboard.html
5. admin-approval.html
6. email-verification.html

---

## ⏱️ Timeline

**Total Time: 4-5 weeks**

- Week 1: Database + Email Verification
- Week 2: Payment Integration
- Week 3: Practice Mode + Dashboards
- Week 4: Invitation System + Testing
- Week 5: Polish + Deployment

---

## 🚀 Next Immediate Steps

1. Stop current application
2. Add new dependencies to pom.xml
3. Run database migration scripts
4. Add email configuration
5. Add Razorpay configuration
6. Restart application

**Ready to start implementation?**
