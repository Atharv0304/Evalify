@echo off
echo ==========================================
echo Setting up Question Bank Table
echo ==========================================
echo.

mysql -u root -proot online_exam_db < question_bank_schema.sql

if %ERRORLEVEL% EQU 0 (
    echo.
    echo ==========================================
    echo SUCCESS: Question Bank table created!
    echo ==========================================
) else (
    echo.
    echo ==========================================
    echo ERROR: Failed to create table
    echo ==========================================
)

echo.
pause
