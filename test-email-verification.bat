@echo off
echo ========================================
echo EMAIL VERIFICATION SYSTEM TEST
echo ========================================
echo.

echo Cleaning up old test data...
mysql -u root -proot online_exam_db -e "DELETE FROM email_verification_tokens WHERE user_id IN (SELECT user_id FROM users WHERE email = 'test@example.com'); DELETE FROM users WHERE email = 'test@example.com';"

echo.
echo Test 1: Register New Student
echo ========================================
curl -X POST http://localhost:9999/api/auth/register -H "Content-Type: application/json" -d "{\"username\":\"testuser\",\"email\":\"test@example.com\",\"password\":\"Test@123\",\"firstName\":\"Test\",\"lastName\":\"User\",\"role\":\"STUDENT\"}"

echo.
echo.
echo Check console for OTP code!
echo.
pause

echo.
echo Test 2: Try Duplicate Registration (Should Fail)
echo ========================================
curl -X POST http://localhost:9999/api/auth/register -H "Content-Type: application/json" -d "{\"username\":\"testuser2\",\"email\":\"test@example.com\",\"password\":\"Test@123\",\"firstName\":\"Test\",\"lastName\":\"User2\",\"role\":\"STUDENT\"}"

echo.
echo.
pause

echo.
echo Test 3: Check OTP in Database
echo ========================================
mysql -u root -proot online_exam_db -e "SELECT evt.otp, evt.expiry_date, evt.used, u.email FROM email_verification_tokens evt JOIN users u ON evt.user_id = u.user_id WHERE u.email = 'test@example.com';"

echo.
pause

echo.
echo Enter the OTP from console or database:
set /p OTP="OTP: "

echo.
echo Test 4: Verify OTP
echo ========================================
curl -X POST http://localhost:9999/api/auth/verify-otp -H "Content-Type: application/json" -d "{\"email\":\"test@example.com\",\"otp\":\"%OTP%\"}"

echo.
echo.
pause

echo.
echo Test 5: Try Login After Verification
echo ========================================
curl -X POST http://localhost:9999/api/auth/login -H "Content-Type: application/json" -d "{\"username\":\"testuser\",\"password\":\"Test@123\"}"

echo.
echo.
echo ========================================
echo ALL TESTS COMPLETED!
echo ========================================
pause
