@echo off
echo ========================================
echo    Telegram Bot Application Runner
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
echo IMPORTANT: Before running the application, please:
echo 1. Edit Chatbottelegram.java and set your bot credentials
echo 2. Make sure your bot is created via @BotFather
echo 3. Ensure you have internet connection
echo.
echo Press any key to continue or Ctrl+C to cancel...
pause >nul

echo.
echo Starting Telegram Bot Application...
echo This will start both the bot and admin panel
echo.

java -cp "target/classes;target/dependency/*" com.mycompany.chatbottelegram.Chatbottelegram

echo.
echo Application stopped.
pause 