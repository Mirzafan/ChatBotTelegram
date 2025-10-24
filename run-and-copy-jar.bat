@echo off
REM ========================================
REM    Build, Copy, dan Jalankan JAR Chatbot Telegram
REM ========================================

REM Build JAR
call mvn clean package
if %errorlevel% neq 0 (
    echo ERROR: Build failed!
    pause
    exit /b 1
)

REM Copy/Rename fat jar ke chatbottelegram.jar di folder utama
if exist target\chatbottelegram-1.0-SNAPSHOT.jar (
    copy /Y target\chatbottelegram-1.0-SNAPSHOT.jar chatbottelegram.jar
    echo JAR berhasil dicopy ke chatbottelegram.jar
) else (
    echo ERROR: JAR tidak ditemukan di target\chatbottelegram-1.0-SNAPSHOT.jar
    pause
    exit /b 1
)

REM Jalankan JAR
java -jar chatbottelegram.jar
pause 