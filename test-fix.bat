@echo off
echo Testing Chat Bot Telegram Application...
echo.

cd /d "C:\Users\Abyan Ahmad\Documents\NetBeansProjects\chatbottelegram"

echo Building project...
call mvnw.cmd clean compile

echo.
echo Running application...
call mvnw.cmd exec:java -Dexec.mainClass="com.mycompany.chatbottelegram.Chatbottelegram"

echo.
echo Test completed.
pause 