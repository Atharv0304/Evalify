@echo off
echo ========================================
echo Starting Online Exam System
echo ========================================
echo.
echo Checking MySQL...
tasklist | findstr "mysqld" >nul
if errorlevel 1 (
    echo ERROR: MySQL is not running!
    echo Please start MySQL first.
    pause
    exit /b 1
)
echo MySQL is running ✓
echo.

echo Cleaning previous build...
call mvn clean >nul 2>&1
echo.

echo Starting Spring Boot Application...
echo Please wait for "Started OnlineExamSystemApplication" message
echo Then open browser: http://localhost:8081
echo.
echo Login as Admin: admin / admin123
echo.
echo ========================================
echo.

call mvn spring-boot:run

pause
