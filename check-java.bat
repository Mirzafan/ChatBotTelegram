@echo off
echo ========================================
echo    Java Version Check & Build Helper
echo ========================================
echo.

echo Checking Java installation...
echo.

echo JAVA_HOME: %JAVA_HOME%
echo.

echo Java version:
java -version
echo.

echo Java compiler version:
javac -version
echo.

echo Maven version:
mvn -version
echo.

echo ========================================
echo    Building Project
echo ========================================
echo.

echo Cleaning and building project...
call mvn clean compile

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo ERROR: Build failed!
    echo.
    echo Possible solutions:
    echo 1. Make sure JAVA_HOME points to JDK 23
    echo 2. Check if Maven is properly installed
    echo 3. Try running: mvn clean compile -X
    echo.
    pause
    exit /b 1
)

echo.
echo Build successful!
echo.
echo You can now run the application or tests.
echo.
pause 