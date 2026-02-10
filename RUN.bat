@echo off
echo ========================================
echo   ULTIMATE FIX - Starting Application
echo ========================================
echo.

REM Kill all Java processes
taskkill /F /IM java.exe /T >nul 2>&1
timeout /t 2 /nobreak >nul

REM Clean everything
echo Cleaning...
call mvn clean >nul 2>&1

REM Compile
echo Compiling...
call mvn compile >nul 2>&1

REM Start
echo.
echo Starting application...
echo WAIT FOR: "Started OnlineExamSystemApplication"
echo.
call mvn spring-boot:run

pause
