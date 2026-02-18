@echo off
echo ========================================
echo Creator Registration & Login Test
echo ========================================
echo.

echo 1. Testing Creator Registration...
curl -X POST http://localhost:8081/api/creator/register ^
  -H "Content-Type: application/json" ^
  -d "{\"name\":\"Test Creator\",\"email\":\"testcreator@example.com\",\"password\":\"test123\"}"
echo.
echo.

echo 2. Check your email for verification link!
echo    Format: http://localhost:8081/api/creator/verify?token=YOUR_TOKEN
echo.
pause

echo 3. Enter verification token from email:
set /p TOKEN="Token: "
echo.

echo 4. Testing Email Verification...
curl -X GET "http://localhost:8081/api/creator/verify?token=%TOKEN%"
echo.
echo.

pause

echo 5. Testing Creator Login...
curl -X POST http://localhost:8081/api/creator/login ^
  -H "Content-Type: application/json" ^
  -d "{\"email\":\"testcreator@example.com\",\"password\":\"test123\"}"
echo.
echo.

echo ========================================
echo Test Complete!
echo ========================================
pause
