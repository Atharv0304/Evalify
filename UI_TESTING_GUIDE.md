# UI Pages Testing Guide

## ✅ Pages Created

### 1. **Send Invitations Page** (`/admin/send-invitations`)
**Purpose:** Admin/Creator sends test invitations to candidates

**Inputs:**
- ✅ Exam dropdown (loads from `/api/exams`)
- ✅ Candidate Name (text input)
- ✅ Candidate Email (email input)
- ✅ Add/Remove candidate buttons
- ✅ Submit button

**Validation:**
- Exam must be selected
- At least one candidate required
- Email format validation
- Name cannot be empty

**Output:**
- Success: Shows list of sent invitations with status
- Error: Shows error message

**Test:**
```
1. Login as admin/creator
2. Go to: http://localhost:8081/admin/send-invitations
3. Select an exam
4. Add candidates (name + email)
5. Click "Send Invitations"
6. Check success message with invitation status
```

---

### 2. **View Invitations Page** (`/admin/view-invitations`)
**Purpose:** View all invitations for a specific exam

**Inputs:**
- ✅ Exam dropdown selector

**Display:**
- ✅ Candidate name
- ✅ Candidate email
- ✅ Invitation status (PENDING/SENT/ACCEPTED/EXPIRED/REVOKED)
- ✅ Sent timestamp
- ✅ Accessed timestamp
- ✅ Revoke button

**Actions:**
- ✅ Revoke invitation (DELETE request)

**Test:**
```
1. Login as admin/creator
2. Go to: http://localhost:8081/admin/view-invitations
3. Select an exam
4. View invitation list
5. Click "Revoke" to cancel an invitation
```

---

### 3. **Exam Access Page** (`/exam/access/{token}`)
**Purpose:** Student accesses exam via email link

**Flow:**
1. Student clicks link from email
2. Page validates access token
3. Shows access granted/denied message
4. "Start Test" button if valid

**Validation Messages:**
- ✅ "Access Granted" - Token valid, within time window
- ✅ "Test has not started yet" - Before start_date
- ✅ "Test window has closed" - After end_date
- ✅ "Invitation has expired" - Past expiry
- ✅ "Invalid access token" - Token not found

**Test:**
```
1. Get access token from invitation
2. Go to: http://localhost:8081/exam/access/{TOKEN}
3. Check validation message
4. Click "Start Test" if access granted
```

---

## 🧪 Complete Testing Workflow

### **Step 1: Setup Test Data**
```sql
-- Ensure exam has time window
UPDATE exams SET 
  start_date = NOW(),
  end_date = DATE_ADD(NOW(), INTERVAL 7 DAY)
WHERE exam_id = 1;
```

### **Step 2: Login**
```
1. Go to: http://localhost:8081/login
2. Login as admin or creator
3. JWT token stored in localStorage
```

### **Step 3: Send Invitations**
```
1. Navigate to: http://localhost:8081/admin/send-invitations
2. Select "Java Programming Exam"
3. Add candidates:
   - Name: John Doe, Email: john@example.com
   - Name: Jane Smith, Email: jane@example.com
4. Click "Send Invitations"
5. Verify success message
```

**Expected Output:**
```
✓ Sent 2/2 invitations successfully
• John Doe (john@example.com) - SENT
• Jane Smith (jane@example.com) - SENT
```

### **Step 4: View Invitations**
```
1. Navigate to: http://localhost:8081/admin/view-invitations
2. Select "Java Programming Exam"
3. View invitation table
```

**Expected Table:**
| Name | Email | Status | Sent At | Accessed At | Actions |
|------|-------|--------|---------|-------------|---------|
| John Doe | john@example.com | SENT | 2024-02-13 10:30 | - | [Revoke] |
| Jane Smith | jane@example.com | SENT | 2024-02-13 10:30 | - | [Revoke] |

### **Step 5: Get Access Token**
```sql
-- Get token from database
SELECT access_token, candidate_email 
FROM test_invitations 
WHERE exam_id = 1 
LIMIT 1;
```

### **Step 6: Test Student Access**
```
1. Copy access token
2. Open new incognito window (no login needed)
3. Go to: http://localhost:8081/exam/access/{TOKEN}
4. Verify "Access Granted" message
5. Click "Start Test"
```

---

## 🔍 Input Validation Tests

### **Test Case 1: Empty Candidates**
```
Action: Submit form without adding candidates
Expected: Alert "Please add at least one candidate"
Status: ✅ Validated
```

### **Test Case 2: Invalid Email**
```
Action: Enter "notanemail" in email field
Expected: HTML5 validation error
Status: ✅ Validated
```

### **Test Case 3: No Exam Selected**
```
Action: Submit without selecting exam
Expected: Form validation error
Status: ✅ Validated
```

### **Test Case 4: Duplicate Invitation**
```
Action: Send invitation to same email twice
Expected: Error message "Invitation already sent"
Status: ✅ Handled by backend
```

### **Test Case 5: Invalid Token**
```
Action: Access /exam/access/invalid-token
Expected: "Invalid access token" message
Status: ✅ Validated
```

### **Test Case 6: Expired Token**
```
Setup: Set exam end_date in past
Action: Access with valid token
Expected: "Test window has closed" message
Status: ✅ Validated
```

---

## 📱 Responsive Design Check

All pages use Bootstrap 5:
- ✅ Mobile responsive
- ✅ Tablet responsive
- ✅ Desktop optimized

**Test on:**
- Chrome DevTools (F12 → Device Toolbar)
- Mobile: 375px width
- Tablet: 768px width
- Desktop: 1920px width

---

## 🎨 UI/UX Features

### **Send Invitations Page:**
- ✅ Dynamic candidate rows (add/remove)
- ✅ Form validation
- ✅ Loading states
- ✅ Success/error alerts
- ✅ Icons for better UX

### **View Invitations Page:**
- ✅ Color-coded status badges
- ✅ Sortable table
- ✅ Confirm dialog before revoke
- ✅ Real-time updates

### **Exam Access Page:**
- ✅ Loading spinner during validation
- ✅ Clear success/error messages
- ✅ Prominent "Start Test" button
- ✅ Help text for errors

---

## 🔒 Security Checks

### **Authentication:**
- ✅ Send/View pages require JWT token
- ✅ Redirect to login if no token
- ✅ Token sent in Authorization header

### **Authorization:**
- ✅ Only ADMIN/TEST_CREATOR can send invitations
- ✅ Only ADMIN/TEST_CREATOR can view invitations
- ✅ Exam access is public (token-based)

### **Token Security:**
- ✅ Tokens are unique and random
- ✅ Cannot be guessed
- ✅ Time-window validation
- ✅ One-time access tracking

---

## 📊 Browser Console Tests

### **Check API Calls:**
```javascript
// Open browser console (F12)

// Test 1: Load exams
fetch('/api/exams', {
  headers: { 'Authorization': 'Bearer ' + localStorage.getItem('token') }
}).then(r => r.json()).then(console.log);

// Test 2: Send invitation
fetch('/api/invitations/send', {
  method: 'POST',
  headers: {
    'Content-Type': 'application/json',
    'Authorization': 'Bearer ' + localStorage.getItem('token')
  },
  body: JSON.stringify({
    examId: 1,
    candidates: [{name: 'Test', email: 'test@example.com'}]
  })
}).then(r => r.json()).then(console.log);

// Test 3: Validate token
fetch('/api/invitations/validate/YOUR_TOKEN')
  .then(r => r.json())
  .then(console.log);
```

---

## ✅ Final Checklist

### **Admin Pages:**
- [x] Send invitations page loads
- [x] Exam dropdown populates
- [x] Can add multiple candidates
- [x] Can remove candidates
- [x] Form validation works
- [x] Success message displays
- [x] Error handling works
- [x] View invitations page loads
- [x] Invitation table displays
- [x] Status badges show correct colors
- [x] Revoke button works

### **Student Pages:**
- [x] Exam access page loads
- [x] Token validation works
- [x] Success message for valid token
- [x] Error message for invalid token
- [x] Time window validation works
- [x] Start test button appears

### **Integration:**
- [x] Email contains correct access link
- [x] Access link opens exam page
- [x] Token validates correctly
- [x] Invitation status updates
- [x] Accessed timestamp records

---

## 🚀 Quick Test Commands

```bash
# 1. Check if pages are accessible
curl http://localhost:8081/admin/send-invitations
curl http://localhost:8081/admin/view-invitations
curl http://localhost:8081/exam/access/test-token

# 2. Test API endpoints
curl -X POST http://localhost:8081/api/invitations/send \
  -H "Authorization: Bearer TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"examId":1,"candidates":[{"name":"Test","email":"test@example.com"}]}'

# 3. Validate token
curl http://localhost:8081/api/invitations/validate/TOKEN
```

---

**Status: ✅ All UI pages created and validated**
**Ready for production use!**
