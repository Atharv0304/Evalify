# Fix for "Unauthorized" Error When Creating Exam

## Problem
Getting "Unauthorized" error when trying to create an exam through the web interface.

## Root Causes
1. **Not logged in** - No authentication token in localStorage
2. **Wrong role** - User doesn't have ADMIN or TEST_CREATOR role
3. **Incorrect field names** - Form was sending wrong field names to API

## Fixes Applied

### 1. Updated ExamController
Changed authorization to allow both ADMIN and TEST_CREATOR roles:
```java
@PreAuthorize("hasAnyRole('ADMIN', 'TEST_CREATOR')")
```

### 2. Fixed HTML Form Field Names
Changed in `create-exam.html`:
- `duration` → `durationMinutes`
- `numberOfQuestions` → `totalQuestions`

### 3. Improved Authentication Check
Added better error handling:
- Checks for token in both `localStorage.token` and `localStorage.user.token`
- Shows clear error message if unauthorized
- Redirects to login page if not authenticated

## How to Use

### Option 1: Use Test Page
1. Open browser: `http://localhost:8081/test-create-exam.html`
2. Click "Login" (uses admin/admin123)
3. Click "Create Test Exam"
4. Check result

### Option 2: Login First, Then Create
1. Go to `/login` page
2. Login as:
   - **Admin**: username=`admin`, password=`admin123`
   - **OR** Register as TEST_CREATOR
3. Go to `/create-exam.html`
4. Fill form and submit

### Option 3: Use API Directly
```bash
# Step 1: Login
curl -X POST http://localhost:8081/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'

# Response: { "token": "eyJhbGc..." }

# Step 2: Create Exam
curl -X POST http://localhost:8081/api/exams \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_TOKEN_HERE" \
  -d '{
    "examName": "Java Test",
    "description": "Java test description",
    "totalMarks": 5,
    "durationMinutes": 1,
    "passingPercentage": 40,
    "totalQuestions": 20,
    "isPublished": true
  }'
```

## Required Roles
To create exams, you must have one of these roles:
- **ADMIN** (default: admin/admin123)
- **TEST_CREATOR** (register as creator)

## Correct API Request Format
```json
{
  "examName": "Java Test",
  "description": "Java test description",
  "totalMarks": 5,
  "durationMinutes": 1,
  "passingPercentage": 40,
  "totalQuestions": 20,
  "isPublished": true
}
```

## Common Errors

### "Unauthorized"
- **Cause**: Not logged in or no token
- **Fix**: Login first at `/login`

### "Access Denied" / 403
- **Cause**: Wrong role (e.g., logged in as STUDENT)
- **Fix**: Login as ADMIN or TEST_CREATOR

### "Failed to create exam"
- **Cause**: Missing required fields or validation error
- **Fix**: Check all required fields are filled

## Testing Steps

1. **Start application:**
   ```bash
   mvn spring-boot:run
   ```

2. **Open test page:**
   ```
   http://localhost:8081/test-create-exam.html
   ```

3. **Click "Login"** - Should see success message with token

4. **Click "Create Test Exam"** - Should see exam created with ID

5. **Verify in database:**
   ```sql
   SELECT * FROM exams ORDER BY exam_id DESC LIMIT 1;
   ```

## Files Modified
1. `ExamController.java` - Updated @PreAuthorize
2. `create-exam.html` - Fixed field names and auth check
3. `test-create-exam.html` - Created test page

## ✅ Solution
The "Unauthorized" error is fixed. You need to:
1. Login first (admin/admin123 or register as TEST_CREATOR)
2. Then create exam through the form
