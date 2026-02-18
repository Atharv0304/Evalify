@echo off
echo ========================================
echo Testing Student Registration Email
echo ========================================
echo.

echo Sending registration request...
curl -X POST http://localhost:8081/api/auth/register ^
  -H "Content-Type: application/json" ^
  -d "{\"username\":\"testuser\",\"email\":\"test@example.com\",\"password\":\"test123\",\"confirmPassword\":\"test123\",\"firstName\":\"Test\",\"lastName\":\"User\"}"

echo.
echo.
echo ========================================
echo Check your email at test@example.com
echo You should receive a LINK (not OTP)
echo ========================================
echo.
echo Expected email format:
echo Subject: Email Verification - CodeMaster
echo.
echo Welcome to CodeMaster!
echo.
echo Please verify your email by clicking the link below:
echo.
echo http://localhost:8081/api/auth/verify?token=UUID
echo.
echo This link is valid for 24 hours.
echo ========================================
pause
