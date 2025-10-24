@echo off
echo ========================================
echo    Database Connection Test
echo ========================================
echo.

echo Building project...
call mvn clean compile

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo ERROR: Build failed!
    echo Please check the error messages above.
    pause
    exit /b 1
)

echo.
echo Build successful!
echo.
echo Testing database connection and MemberDAO...
echo.

java -cp "target/classes;target/dependency/*" TestDatabaseConnection

echo.
echo Database test completed.
pause 