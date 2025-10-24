@echo off
REM ========================================
REM    Build & Run JAR Chatbot Telegram
REM ========================================

REM Build JAR
call mvn clean package
if %errorlevel% neq 0 (
    echo ERROR: Build failed!
    pause
    exit /b 1
)

REM Jalankan JAR hasil build
if exist target\chatbottelegram-1.0-SNAPSHOT.jar (
    java -jar target\chatbottelegram-1.0-SNAPSHOT.jar
) else (
    echo ERROR: JAR tidak ditemukan di target\chatbottelegram-1.0-SNAPSHOT.jar
)
pause 