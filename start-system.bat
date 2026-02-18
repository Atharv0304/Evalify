@echo off
echo Starting Online Exam System...
echo.
echo Checking MySQL connection...
mysql -u root -proot -e "SELECT 'MySQL Connected' as status;" 2>nul
if errorlevel 1 (
    echo ERROR: MySQL not running or wrong credentials
    pause
    exit /b 1
)

echo.
echo Starting Spring Boot application...
start /B mvn spring-boot:run

echo.
echo Waiting for application to start...
timeout /t 10 /nobreak >nul

echo.
echo Testing endpoints...
curl -s http://localhost:8081/api/exams >nul 2>&1
if errorlevel 1 (
    echo WARNING: Application may not be ready yet
) else (
    echo SUCCESS: Application is running!
    echo.
    echo Access URLs:
    echo - Send Invitations: http://localhost:8081/admin/send-invitations
    echo - View Invitations: http://localhost:8081/admin/view-invitations
    echo - Login: http://localhost:8081/login
)

echo.
pause
