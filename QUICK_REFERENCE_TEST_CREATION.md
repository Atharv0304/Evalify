# Quick Reference - Test Creation

## 🚀 3-Step Process

### Step 1: Create Test
```
Provide:
✓ Test Name
✓ Test Password
✓ Allowed Student Emails (optional)
✓ Marks Per Question
✓ Duration (in hours)

Click: "Create Test & Add Questions"
```

### Step 2: Add Questions
```
For each question:
✓ Question Text
✓ Option A, B, C, D
✓ Correct Answer (A/B/C/D)

Click: "Add Question"
Repeat for all questions
```

### Step 3: Complete
```
Click: "Done - Complete Test"
Result: Test Created Successfully!
```

---

## 📋 API Quick Reference

| Action | Method | Endpoint |
|--------|--------|----------|
| Create Test | POST | `/api/test-creation/create` |
| Add Question | POST | `/api/test-creation/add-question?marksPerQuestion=X` |
| Complete Test | POST | `/api/test-creation/complete/{examId}` |

---

## 💡 Key Features

- ✅ Password protected tests
- ✅ Email whitelist for students
- ✅ Uniform marks per question
- ✅ Auto-calculated totals
- ✅ MCQ questions only
- ✅ Auto-published on completion

---

## 🎯 Access

**UI:** `/create-test.html`
**Role Required:** TEST_CREATOR
**Auth:** JWT Token in localStorage

---

## ⚡ Quick Example

```javascript
// Step 1
POST /api/test-creation/create
{
  "testName": "Java Quiz",
  "testPassword": "java123",
  "allowedEmails": ["student@test.com"],
  "marksPerQuestion": 2,
  "durationHours": 1
}

// Step 2 (repeat)
POST /api/test-creation/add-question?marksPerQuestion=2
{
  "examId": 15,
  "questionText": "What is Java?",
  "optionA": "Language",
  "optionB": "Coffee",
  "optionC": "Island",
  "optionD": "All",
  "correctAnswer": "A"
}

// Step 3
POST /api/test-creation/complete/15
```

---

## 📊 What Gets Created

- Exam record with encrypted password
- Allowed student email records
- Question records with specified marks
- Auto-calculated total questions & marks
- Published test ready for students
