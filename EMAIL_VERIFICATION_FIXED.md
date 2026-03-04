# Email Verification System - Fixed

## Issues Fixed

### 1. **Database Column Mapping Issue**
- **Problem**: EmailVerificationToken entity had `@Column(name = "id")` but database has `token_id`
- **Fix**: Changed to `@Column(name = "token_id")`

### 2. **OTP Comparison Issue**
- **Problem**: OTP comparison was failing due to potential whitespace
- **Fix**: Added `.trim()` to both sides of OTP comparison

### 3. **Re-registration with Unverified Email**
- **Problem**: Users couldn't re-register if email verification failed
- **Fix**: 
  - Modified `register()` method to delete unverified users before re-registration
  - Only verified emails are protected from re-registration
  - Unverified accounts can be replaced with new registration

### 4. **Resend Verification OTP**
- **Added**: New endpoint `/api/auth/resend-verification`
- **Functionality**: Generates and sends new OTP to unverified users

## API Endpoints

### Register (Student/Creator)
```
POST /api/auth/register
Content-Type: application/json

{
  "username": "testuser",
  "email": "test@example.com",
  "password": "Test@123",
  "firstName": "Test",
  "lastName": "User",
  "role": "STUDENT"  // or "CREATOR"
}
```

### Verify OTP
```
POST /api/auth/verify-otp
Content-Type: application/json

{
  "email": "test@example.com",
  "otp": "123456"
}
```

### Resend Verification OTP
```
POST /api/auth/resend-verification
Content-Type: application/json

{
  "email": "test@example.com"
}
```

## How It Works

### Registration Flow
1. User registers with email
2. System creates user with `email_verified = false`
3. OTP generated and sent to email (valid for 10 minutes)
4. User enters OTP on verification page
5. System verifies OTP and sets `email_verified = true`
6. User can now login

### Failed Verification Flow
1. If OTP expires or user doesn't verify
2. User can click "Resend" to get new OTP
3. OR user can re-register with same email
4. System will delete old unverified account and create new one

### Re-registration Logic
- **Verified Email**: Cannot re-register (shows error)
- **Unverified Email**: Old account deleted, new account created
- **New Username Required**: Even for re-registration

## Testing

### Test Student Registration
```bash
curl -X POST http://localhost:9999/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "student1",
    "email": "student@test.com",
    "password": "Test@123",
    "firstName": "Test",
    "lastName": "Student",
    "role": "STUDENT"
  }'
```

### Test Creator Registration
```bash
curl -X POST http://localhost:9999/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "creator1",
    "email": "creator@test.com",
    "password": "Test@123",
    "firstName": "Test",
    "lastName": "Creator",
    "role": "CREATOR"
  }'
```

### Check OTP in Database
```sql
SELECT evt.otp, evt.expiry_date, evt.used, u.email 
FROM email_verification_tokens evt 
JOIN users u ON evt.user_id = u.user_id 
WHERE u.email = 'test@example.com';
```

## Files Modified

1. `EmailVerificationToken.java` - Fixed column mapping
2. `AuthServiceImpl.java` - Added trim(), re-registration logic, resend OTP
3. `AuthService.java` - Added resendVerificationOtp method
4. `AuthController.java` - Added resend-verification endpoint

## Start Application

Run: `start-app-fixed.bat`

Or manually:
```bash
mvn spring-boot:run
```

Application runs on: **http://localhost:9999**

## Notes

- OTP is valid for 10 minutes
- OTP is printed in console logs for testing
- Email service must be configured in application.properties
- Unverified accounts are automatically cleaned up on re-registration
