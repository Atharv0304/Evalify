@echo off
echo ========================================
echo   CREATOR EXAM SYSTEM - INSTALLATION
echo ========================================
echo.

echo [1/3] Creating database tables...
mysql -u root -proot online_exam_db < creator_system_schema.sql
if errorlevel 1 (
    echo ERROR: Failed to create tables
    pause
    exit /b 1
)
echo Tables created successfully!
echo.

echo [2/3] Compiling new code...
call mvn clean compile
if errorlevel 1 (
    echo ERROR: Compilation failed
    pause
    exit /b 1
)
echo Compilation successful!
echo.

echo [3/3] Starting application...
echo.
echo ========================================
echo   CREATOR SYSTEM READY!
echo ========================================
echo.
echo CREATOR LOGIN:
echo   Username: creator1
echo   Password: password
echo   (Default password is 'password')
echo.
echo API ENDPOINTS:
echo   POST /api/creator/exams - Create exam
echo   GET  /api/creator/exams - Get my exams
echo   PUT  /api/creator/exams/{id}/publish - Publish exam
echo   GET  /api/creator/exams/{id}/results - View results
echo.
echo   POST /api/student/exams/{id}/start - Start exam
echo   POST /api/student/exams/submit - Submit exam
echo.
echo ========================================
echo.

call mvn spring-boot:run

pause
