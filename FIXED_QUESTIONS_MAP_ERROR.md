# Fixed: "questions.map is not a function" Error

## Root Cause Analysis

The error occurred in `create-exam.html` at line 286 when trying to call `.map()` on the API response.

### Problem Chain:
1. **Frontend**: Called `/api/question-bank/language/${language}`
2. **Backend Controller**: Used `Integer.parseInt(auth.getName())` which failed
3. **Result**: API returned error object instead of array
4. **Frontend**: Tried to call `.map()` on non-array object → ERROR

## Fixes Applied

### 1. Backend Controller Fix
**File**: `QuestionBankController.java`

**Before**:
```java
Integer creatorId = Integer.parseInt(auth.getName()); // FAILS - username is string
```

**After**:
```java
User user = userRepository.findByUsername(auth.getName())
    .orElseThrow(() -> new RuntimeException("User not found"));
Integer creatorId = user.getUserId(); // WORKS - gets actual user ID
```

**Added**:
- Proper authentication handling
- Error handling that returns empty array on failure
- UserRepository injection

### 2. Frontend Fix
**File**: `create-exam.html`

**Before**:
```javascript
const questions = await response.json();
list.innerHTML = questions.map(q => ...) // FAILS if questions is not array
```

**After**:
```javascript
const data = await response.json();
const questions = Array.isArray(data) ? data : (data.questions || []);

if (!Array.isArray(questions) || questions.length === 0) {
    // Show warning message
    return;
}

list.innerHTML = questions.map(q => ...) // SAFE - always array
```

**Added**:
- Array type checking
- Handles both array and object responses
- Console logging for debugging
- Better error messages
- Graceful fallback to manual question entry

## Testing Steps

1. **Start Application**:
   ```bash
   mvn spring-boot:run
   ```

2. **Login as Test Creator**

3. **Create New Test**:
   - Fill test details
   - Select language
   - Click "Use Question Bank"

4. **Expected Results**:
   - ✅ No "questions.map" error
   - ✅ Shows empty message if no questions
   - ✅ Shows questions list if available
   - ✅ Console shows API response for debugging

## Error Prevention

### Backend:
- ✅ Never parse username as integer
- ✅ Always fetch user from database
- ✅ Return consistent data types (array)
- ✅ Add try-catch with proper error responses

### Frontend:
- ✅ Always validate array before .map()
- ✅ Use Array.isArray() check
- ✅ Handle both success and error responses
- ✅ Add console.log for debugging
- ✅ Show user-friendly error messages

## Files Modified

1. ✅ `QuestionBankController.java` - Fixed authentication
2. ✅ `create-exam.html` - Added array validation

## Status

✅ **FIXED** - Error resolved with proper authentication and array validation
