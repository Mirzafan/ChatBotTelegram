@echo off
echo ========================================
echo    Telegram Bot Test Runner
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
echo IMPORTANT: Before running the test, please:
echo 1. Edit TestBotSimple.java and set your bot credentials
echo 2. Make sure your bot is created via @BotFather
echo 3. Ensure you have internet connection
echo.
echo Press any key to continue or Ctrl+C to cancel...
pause >nul

echo.
echo Running bot test...
echo.

java -cp "target/classes;target/dependency/*" TestBotSimple

echo.
echo Test completed.
pause 