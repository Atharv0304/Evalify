@echo off
echo Checking database tables...
echo.

mysql -u root -proot -e "USE online_exam_db; SHOW TABLES LIKE 'batch%%';"

echo.
echo If you see 3 tables (batches, batch_invitations, batch_members), tables exist.
echo If you see nothing, run: setup_batch_tables.bat
echo.
pause
