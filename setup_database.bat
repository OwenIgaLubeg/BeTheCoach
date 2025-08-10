@echo off
echo ========================================
echo Be the Champion Coach - Database Setup
echo ========================================
echo.

echo This script will help you set up the database for the Be the Champion Coach project.
echo.

REM Check if MySQL is installed
mysql --version >nul 2>&1
if %errorlevel% neq 0 (
    echo ERROR: MySQL is not installed or not in PATH
    echo Please install MySQL and add it to your system PATH
    pause
    exit /b 1
)

echo MySQL is installed. Proceeding with database setup...
echo.

REM Set database name
set DB_NAME=bethecoach_db

echo Creating database: %DB_NAME%
echo.

REM Run the database schema script
echo Running database schema script...
mysql -u root -p < database_clean_aligned.sql

if %errorlevel% equ 0 (
    echo.
    echo ========================================
    echo Database setup completed successfully!
    echo ========================================
    echo.
    echo Database name: %DB_NAME%
echo Schema file: database_clean_aligned.sql
    echo.
    echo You can now:
    echo 1. Start your Spring Boot application
    echo 2. Access the database using MySQL Workbench
    echo 3. Check the DATABASE_FEATURES_SUMMARY.md for details
    echo.
) else (
    echo.
    echo ========================================
    echo Database setup failed!
    echo ========================================
    echo.
    echo Please check:
    echo 1. MySQL is running
    echo 2. You have proper permissions
    echo 3. The schema file exists
    echo.
)

pause 