@echo off
echo ========================================
echo Running Production Schema Setup
echo ========================================
echo.

cd /d "%~dp0"

echo Executing production_schema.sql...
mysql -u root -proot online_exam_db < src\main\resources\database\production_schema.sql

if %ERRORLEVEL% EQU 0 (
    echo.
    echo ========================================
    echo SUCCESS! Schema updated successfully
    echo ========================================
    echo.
    echo New tables created:
    echo - batches
    echo - batch_members
    echo - programming_questions
    echo - student_progress
    echo - test_access
    echo - performance_analytics
    echo.
    echo Users table updated with new columns
    echo Exams table updated with test features
    echo.
) else (
    echo.
    echo ========================================
    echo ERROR! Schema update failed
    echo ========================================
    echo Please check MySQL connection and credentials
    echo.
)

pause
