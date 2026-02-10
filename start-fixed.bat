@echo off
cls
echo ========================================
echo   Online Exam System - FIXED VERSION
echo ========================================
echo.

echo [1/4] Checking MySQL...
tasklist | findstr "mysqld" >nul
if errorlevel 1 (
    echo ERROR: MySQL is not running!
    echo Please start MySQL first.
    pause
    exit /b 1
)
echo MySQL is running ✓
echo.

echo [2/4] Stopping old processes...
taskkill /F /IM java.exe /T >nul 2>&1
timeout /t 2 /nobreak >nul
echo Old processes stopped ✓
echo.

echo [3/4] Cleaning build...
call mvn clean >nul 2>&1
echo Build cleaned ✓
echo.

echo [4/4] Starting application...
echo.
echo ========================================
echo   WAIT FOR: "Started OnlineExamSystemApplication"
echo   THEN OPEN: http://localhost:8081
echo   LOGIN: admin / admin123
echo ========================================
echo.

call mvn spring-boot:run

pause
