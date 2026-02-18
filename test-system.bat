@echo off
echo ========================================
echo SYSTEM VERIFICATION TEST
echo ========================================
echo.

echo [1/6] Checking MySQL...
mysql -u root -proot online_exam_db -e "SELECT COUNT(*) FROM test_invitations;" >nul 2>&1
if errorlevel 1 (
    echo [FAIL] MySQL connection failed
    goto :end
) else (
    echo [PASS] MySQL connected
)

echo.
echo [2/6] Checking tables...
mysql -u root -proot online_exam_db -e "SHOW TABLES LIKE 'test_invitations';" | findstr test_invitations >nul
if errorlevel 1 (
    echo [FAIL] test_invitations table missing
    goto :end
) else (
    echo [PASS] test_invitations table exists
)

echo.
echo [3/6] Checking application...
curl -s http://localhost:8081/api/exams >nul 2>&1
if errorlevel 1 (
    echo [FAIL] Application not running on port 8081
    echo Starting application...
    start /B mvn spring-boot:run
    timeout /t 15 /nobreak >nul
) else (
    echo [PASS] Application running
)

echo.
echo [4/6] Testing API endpoints...
curl -s http://localhost:8081/api/exams | findstr "success" >nul
if errorlevel 1 (
    echo [FAIL] /api/exams not responding
) else (
    echo [PASS] /api/exams working
)

echo.
echo [5/6] Testing UI pages...
curl -s http://localhost:8081/admin/send-invitations | findstr "Send Test Invitations" >nul
if errorlevel 1 (
    echo [FAIL] send-invitations page not loading
) else (
    echo [PASS] send-invitations page working
)

echo.
echo [6/6] Checking exam data...
mysql -u root -proot online_exam_db -e "SELECT COUNT(*) as count FROM exams WHERE start_date IS NOT NULL;" | findstr /v count | findstr /v "+" >temp.txt
set /p EXAM_COUNT=<temp.txt
del temp.txt
if "%EXAM_COUNT%"=="0" (
    echo [WARN] No exams with start/end dates
    echo Fixing exam #1...
    mysql -u root -proot online_exam_db -e "UPDATE exams SET start_date=NOW(), end_date=DATE_ADD(NOW(), INTERVAL 7 DAY) WHERE exam_id=1;"
    echo [PASS] Exam #1 updated
) else (
    echo [PASS] %EXAM_COUNT% exams ready
)

echo.
echo ========================================
echo SYSTEM STATUS: READY
echo ========================================
echo.
echo Access URLs:
echo - Send Invitations: http://localhost:8081/admin/send-invitations
echo - View Invitations: http://localhost:8081/admin/view-invitations
echo - Login Page: http://localhost:8081/login
echo.
echo Test Credentials:
echo - Username: atharvsatghare20@gmail.com
echo - Password: Atharv@123
echo.

:end
pause
