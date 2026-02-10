@echo off
echo Testing Registration API...
echo.

curl -X POST http://localhost:8081/api/auth/register ^
  -H "Content-Type: application/json" ^
  -d "{\"username\":\"testuser\",\"email\":\"test@example.com\",\"password\":\"test123\",\"firstName\":\"Test\",\"lastName\":\"User\"}"

echo.
echo.
echo Test complete. Check the response above.
pause
