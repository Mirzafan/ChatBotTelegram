@echo off
echo ========================================
echo    Contact Debug Test Runner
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
echo Starting Contact Debug Test...
echo This will show detailed logs for contact processing
echo.

java -cp "target/classes;target/dependency/*" TestContactDebug

echo.
echo Test completed.
pause 