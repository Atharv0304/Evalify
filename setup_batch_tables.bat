@echo off
echo ========================================
echo Creating Batch Tables in Database
echo ========================================
echo.

mysql -u root -proot online_exam_db < add_batch_tables.sql

if %ERRORLEVEL% EQU 0 (
    echo.
    echo ========================================
    echo SUCCESS! Batch tables created.
    echo ========================================
    echo.
    echo Now run: mvn spring-boot:run
    echo.
) else (
    echo.
    echo ========================================
    echo ERROR! Failed to create tables.
    echo ========================================
    echo.
    echo Please check:
    echo 1. MySQL is running
    echo 2. Database 'online_exam_db' exists
    echo 3. Username/password is correct
    echo.
)

pause
