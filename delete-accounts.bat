@echo off
echo ==========================================
echo Delete All Student and Creator Accounts
echo ==========================================
echo.
echo This will delete ALL student and creator accounts.
echo Only the admin account will remain.
echo.
pause

echo.
echo Executing SQL script...
mysql -u root -p online_exam_db < delete_students_creators.sql

if %ERRORLEVEL% EQU 0 (
    echo.
    echo ==========================================
    echo SUCCESS: All student and creator accounts deleted!
    echo ==========================================
) else (
    echo.
    echo ==========================================
    echo ERROR: Failed to delete accounts
    echo ==========================================
)

echo.
pause
