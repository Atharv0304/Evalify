# How to Use - Simple Guide

## Step 1: Generate 1000 Questions

### Open Command Prompt
```
Windows Key + R → type "cmd" → Enter
```

### Navigate to project folder
```
cd c:\Users\nikhi\Desktop\Online_Exam
```

### Run Python script
```
python generate_1000_questions.py
```

**Result:** File `1000_questions_all_languages.json` created with 1002 questions

---

## Step 2: Start the Server

### In same command prompt:
```
mvn spring-boot:run
```

**Wait for:** "Started OnlineExamSystemApplication"

**Server running at:** http://localhost:9999

---

## Step 3: Import Questions Using Postman

### A. Download Postman
- Go to: https://www.postman.com/downloads/
- Install and open

### B. Login to Get Token

1. **Create New Request** → POST
2. **URL:** `http://localhost:9999/api/auth/login`
3. **Body** → raw → JSON:
```json
{
  "username": "creator@example.com",
  "password": "password123"
}
```
4. **Click Send**
5. **Copy the token** from response (long string after "token": "...")

### C. Import Questions

1. **Create New Request** → POST
2. **URL:** `http://localhost:9999/api/question-bank/bulk`
3. **Headers** tab:
   - Key: `Authorization`
   - Value: `Bearer YOUR_TOKEN_HERE` (paste token from step B)
   - Key: `Content-Type`
   - Value: `application/json`
4. **Body** → raw → JSON:
   - Open file: `1000_questions_all_languages.json`
   - Copy ALL content (Ctrl+A, Ctrl+C)
   - Paste in Postman body
5. **Click Send**

**Success message:** "1002 questions created successfully"

---

## Step 4: Create a Test

### A. Open Browser
```
http://localhost:9999/admin/create-exam
```

### B. Login (if needed)
- Username: `creator@example.com`
- Password: `password123`

### C. Fill Test Details
1. **Test Name:** Java Basics Test
2. **Programming Language:** Select "Java" from dropdown
3. **Test Password:** test123
4. **Marks Per Question:** 2
5. **Duration (Hours):** 1
6. Click **"Next: Choose Questions"**

### D. Select Questions
1. Click **"Use Question Bank"**
2. System shows all 167 Java questions
3. **Check boxes** to select questions (select 10-20 questions)
4. Click **"Create Test with Selected Questions"**

**Success!** Test created with selected questions

---

## Step 5: Students Take Test

### A. Student Registration
```
http://localhost:9999/student/register
```
- Fill details and register

### B. Student Login
```
http://localhost:9999/student/login
```

### C. Join Batch/Take Test
1. Go to dashboard
2. Enter batch code (if required)
3. See available tests
4. Click "Start Test"
5. Enter test password: `test123`
6. Answer questions
7. Submit test

### D. View Results
- Results shown immediately after submission
- Score, percentage, pass/fail status

---

## Quick Reference

### Important URLs
- **Admin/Creator Login:** http://localhost:9999/creator/login
- **Create Test:** http://localhost:9999/admin/create-exam
- **Student Login:** http://localhost:9999/student/login
- **Landing Page:** http://localhost:9999/

### Default Credentials
**Creator:**
- Email: `creator@example.com`
- Password: `password123`

**Student:**
- Register new account at `/student/register`

### Question Distribution
- **Java:** 167 questions (50 Easy, 67 Medium, 50 Hard)
- **Python:** 167 questions
- **JavaScript:** 167 questions
- **SQL:** 167 questions
- **C++:** 167 questions
- **C:** 167 questions
- **Total:** 1002 questions

---

## Troubleshooting

### "Python not found"
```
Download from: https://www.python.org/downloads/
Install and check: python --version
```

### "Port 9999 already in use"
```
Change in application.properties:
server.port=8080
```

### "Token expired"
- Login again to get new token
- Token valid for 24 hours

### "Questions not showing"
- Verify import was successful in Postman
- Check response: "1002 questions created successfully"
- Refresh browser (Ctrl+F5)

---

## Video Tutorial Steps

### Part 1: Setup (5 minutes)
1. Open command prompt
2. Navigate to project folder
3. Run `python generate_1000_questions.py`
4. Run `mvn spring-boot:run`
5. Wait for server to start

### Part 2: Import Questions (3 minutes)
1. Open Postman
2. Login to get token
3. Import questions using bulk API
4. Verify success message

### Part 3: Create Test (2 minutes)
1. Open browser → `/admin/create-exam`
2. Fill test details
3. Select language
4. Choose questions from bank
5. Create test

### Part 4: Take Test (3 minutes)
1. Student registers/logs in
2. Finds available test
3. Enters test password
4. Answers questions
5. Submits and views results

---

## Summary

**Total Time:** ~15 minutes to setup everything

**What You Get:**
✅ 1002 questions across 6 languages
✅ Question bank system
✅ Random question selection
✅ Test creation from question bank
✅ Student test-taking interface
✅ Automatic grading
✅ Results dashboard

**Next Steps:**
1. Add more questions using same format
2. Create multiple tests for different topics
3. Invite students to join batches
4. Monitor student performance
