@echo off
echo ========================================
echo    Chat Bot Telegram Application
echo ========================================
echo.

REM Check if Java is installed
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo ERROR: Java is not installed or not in PATH
    echo Please install Java 24 or higher
    pause
    exit /b 1
)

REM Check if Maven is installed
mvn -version >nul 2>&1
if %errorlevel% neq 0 (
    echo ERROR: Maven is not installed or not in PATH
    echo Please install Maven 3.6 or higher
    pause
    exit /b 1
)

echo Java and Maven found. Starting application...
echo.

REM Create logs directory if not exists
if not exist "logs" mkdir logs

REM Clean and compile
echo Building project...
call mvn clean compile
if %errorlevel% neq 0 (
    echo ERROR: Build failed
    pause
    exit /b 1
)

echo.
echo Build successful! Starting application...
echo.

REM Run the application
call mvn exec:java -Dexec.mainClass="com.mycompany.chatbottelegram.Chatbottelegram"

echo.
echo Application stopped.
pause 