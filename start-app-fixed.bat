@echo off
cd /d "%~dp0"
echo Starting Online Exam System...
echo Application will be available at http://localhost:9999
echo.
mvn spring-boot:run
pause
