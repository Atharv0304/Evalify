# Password Field Mapping Issue - Fix Guide

## Problem
Getting error: "Batch password is required" even though password is entered in UI.

## Root Causes & Fixes Applied

### 1. Added Explicit JSON Property Mapping
**File**: `BatchCreateRequest.java`

Added `@JsonProperty` annotations to ensure exact field name matching:

```java
@JsonProperty("batchPassword")
@NotBlank(message = "Batch password is required")
@Size(min = 6, max = 50, message = "Batch password must be between 6 and 50 characters")
private String batchPassword;
```

### 2. Fixed Frontend Variable Naming
**File**: `creator-create-batch.html`

Changed from `password` to `batchPassword` for consistency:

```javascript
// OLD (inconsistent)
const password = document.getElementById('batchPassword').value;
const requestBody = {
    batchPassword: password  // Variable name mismatch
};

// NEW (consistent)
const batchPassword = document.getElementById('batchPassword').value;
const requestBody = {
    batchPassword: batchPassword  // Exact match
};
```

### 3. Enhanced Logging
**Both Frontend & Backend**

Frontend console logs:
```javascript
console.log('Batch Password:', batchPassword);
console.log('Password Length:', batchPassword.length);
```

Backend logs:
```java
System.out.println("Batch Password: [" + request.getBatchPassword() + "]");
System.out.println("Password is null: " + (request.getBatchPassword() == null));
System.out.println("Password is empty: " + (request.getBatchPassword().isEmpty()));
System.out.println("Password Length: " + request.getBatchPassword().length());
```

## Testing Steps

### Step 1: Rebuild the Project
```bash
cd C:\Users\nikhi\Desktop\Online_Exam
mvn clean compile
```

### Step 2: Restart Application
```bash
mvn spring-boot:run
```

### Step 3: Test with Minimal Test Page
Open: `test-batch-minimal.html` in browser

This page shows:
- Exact JSON payload being sent
- Response from server
- All field values

**Default values:**
- Batch Name: "Test Batch 123"
- Batch Password: "password123"
- Description: "Test description"
- Emails: "student1@test.com,student2@test.com"

Click "Send Request" and check:
1. Request Payload section - verify `batchPassword` is present
2. Response section - should show success or specific error

### Step 4: Check Browser Console
Open DevTools (F12) → Console tab

You should see:
```
Sending request...
Payload: {batchName: "Test Batch 123", batchPassword: "password123", ...}
batchPassword value: password123
batchPassword length: 11
batchPassword type: string
```

### Step 5: Check Backend Console
You should see:
```
========== BATCH CREATION START ==========
Raw Request Object: BatchCreateRequest(...)
Batch Name: [Test Batch 123]
Batch Password: [password123]
Password is null: false
Password is empty: false
Password is blank: false
Password Length: 11
==========================================
```

## Common Issues & Solutions

### Issue 1: Password is null in backend
**Symptom**: Backend logs show `Password is null: true`

**Cause**: JSON field name mismatch

**Solution**: Verify JSON payload in Network tab:
1. Open DevTools → Network tab
2. Click "Send Request"
3. Find the POST request to `/api/batch/create`
4. Click on it → Payload tab
5. Verify it shows: `"batchPassword": "password123"`

If it shows `"password": "..."` instead, the frontend is sending wrong field name.

### Issue 2: Password is empty string
**Symptom**: Backend logs show `Password is empty: true`

**Cause**: Input field is empty or being cleared

**Solution**: 
```javascript
// Add this before creating requestBody
console.log('Input field value:', document.getElementById('batchPassword').value);
console.log('Variable value:', batchPassword);
```

### Issue 3: Password has whitespace only
**Symptom**: Backend logs show `Password is blank: true`

**Cause**: Password contains only spaces/tabs

**Solution**: Don't trim the password field:
```javascript
// WRONG
const batchPassword = document.getElementById('batchPassword').value.trim();

// CORRECT
const batchPassword = document.getElementById('batchPassword').value;
```

### Issue 4: Still getting validation error after fixes
**Cause**: Old compiled classes

**Solution**:
```bash
# Clean everything
mvn clean

# Delete target folder manually if needed
rmdir /s /q target

# Rebuild
mvn compile

# Restart
mvn spring-boot:run
```

## Verification Checklist

✅ **Frontend (creator-create-batch.html)**
- [ ] Variable named `batchPassword` (not `password`)
- [ ] Input field ID is `batchPassword`
- [ ] Request body uses `batchPassword: batchPassword`
- [ ] Password is NOT trimmed
- [ ] Console logs show password value and length

✅ **Backend (BatchCreateRequest.java)**
- [ ] Field named `batchPassword`
- [ ] Has `@JsonProperty("batchPassword")` annotation
- [ ] Has `@NotBlank` validation
- [ ] Has `@Size(min=6)` validation
- [ ] Lombok `@Data` generates getters/setters

✅ **Controller (BatchController.java)**
- [ ] Uses `@Valid @RequestBody BatchCreateRequest`
- [ ] Logs show password value
- [ ] Logs show null/empty/blank checks

## Expected JSON Payload

```json
{
  "batchName": "Test Batch 123",
  "batchPassword": "password123",
  "description": "Test description",
  "studentEmails": [
    "student1@test.com",
    "student2@test.com"
  ]
}
```

## Expected Success Response

```json
{
  "success": true,
  "message": "Batch created successfully. Invitations sent!",
  "data": {
    "batchId": 1,
    "batchName": "Test Batch 123",
    "batchCode": "ABC12345",
    "description": "Test description",
    "creatorId": 1,
    "memberCount": 0,
    "isActive": true,
    "createdAt": "2026-02-27T12:10:00",
    "invitedEmails": ["student1@test.com", "student2@test.com"],
    "joinLink": "http://localhost:9999/api/batch/join?batchId=1"
  },
  "error": null
}
```

## Expected Validation Error (if password < 6 chars)

```json
{
  "success": false,
  "message": "Batch password must be between 6 and 50 characters.",
  "error": "Batch password must be between 6 and 50 characters.",
  "data": {
    "batchPassword": "Batch password must be between 6 and 50 characters"
  }
}
```

## Quick Test with cURL

```bash
# Test with valid data
curl -X POST http://localhost:9999/api/batch/create ^
  -H "Content-Type: application/json" ^
  -d "{\"batchName\":\"Test Batch\",\"batchPassword\":\"password123\",\"description\":\"Test\",\"studentEmails\":[\"test@test.com\"]}"

# Expected: 200 OK with success response

# Test with short password
curl -X POST http://localhost:9999/api/batch/create ^
  -H "Content-Type: application/json" ^
  -d "{\"batchName\":\"Test Batch\",\"batchPassword\":\"12345\",\"description\":\"Test\",\"studentEmails\":[\"test@test.com\"]}"

# Expected: 400 with validation error

# Test with missing password
curl -X POST http://localhost:9999/api/batch/create ^
  -H "Content-Type: application/json" ^
  -d "{\"batchName\":\"Test Batch\",\"description\":\"Test\",\"studentEmails\":[\"test@test.com\"]}"

# Expected: 400 with "Batch password is required"
```

## Files Modified

1. ✅ `BatchCreateRequest.java` - Added @JsonProperty annotations
2. ✅ `creator-create-batch.html` - Fixed variable naming
3. ✅ `BatchController.java` - Enhanced logging
4. ✅ `test-batch-minimal.html` - Created test page

## Next Steps

1. **Rebuild**: `mvn clean compile`
2. **Restart**: `mvn spring-boot:run`
3. **Test**: Open `test-batch-minimal.html`
4. **Verify**: Check both browser and backend console logs
5. **Debug**: If still failing, check Network tab payload

The password field should now be correctly mapped from frontend to backend!
