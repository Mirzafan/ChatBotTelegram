@echo off
echo ========================================
echo    Build Fix Script
echo ========================================
echo.

echo This script will try different build methods to fix Java version issues.
echo.

echo Method 1: Standard Maven Build
echo ----------------------------------------
call mvn clean compile

if %ERRORLEVEL% EQU 0 (
    echo.
    echo ✅ Build successful with standard Maven!
    goto :success
)

echo.
echo Method 2: Maven with explicit Java version
echo ----------------------------------------
call mvn clean compile -Dmaven.compiler.release=23

if %ERRORLEVEL% EQU 0 (
    echo.
    echo ✅ Build successful with explicit Java version!
    goto :success
)

echo.
echo Method 3: Maven Wrapper
echo ----------------------------------------
call .\mvnw.cmd clean compile

if %ERRORLEVEL% EQU 0 (
    echo.
    echo ✅ Build successful with Maven Wrapper!
    goto :success
)

echo.
echo Method 4: Maven Wrapper with explicit Java version
echo ----------------------------------------
call .\mvnw.cmd clean compile -Dmaven.compiler.release=23

if %ERRORLEVEL% EQU 0 (
    echo.
    echo ✅ Build successful with Maven Wrapper + explicit Java version!
    goto :success
)

echo.
echo ❌ All build methods failed!
echo.
echo Please check:
echo 1. Java installation (run check-java.bat)
echo 2. Maven installation
echo 3. JAVA_HOME environment variable
echo 4. pom.xml configuration
echo.
pause
exit /b 1

:success
echo.
echo 🎉 Build completed successfully!
echo.
echo You can now run:
echo - run-app.bat (to start the application)
echo - test-contact-debug.bat (to test contact functionality)
echo - test-database.bat (to test database)
echo.
pause 