@echo off
echo ========================================
echo    Downloading Maven Dependencies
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

echo Java found. Checking for Maven...

REM Try to find Maven in common locations
set MAVEN_HOME=
if exist "C:\Program Files\Apache\maven\bin\mvn.cmd" (
    set MAVEN_HOME=C:\Program Files\Apache\maven
    set PATH=%MAVEN_HOME%\bin;%PATH%
    echo Found Maven in: %MAVEN_HOME%
) else if exist "C:\apache-maven-3.9.6\bin\mvn.cmd" (
    set MAVEN_HOME=C:\apache-maven-3.9.6
    set PATH=%MAVEN_HOME%\bin;%PATH%
    echo Found Maven in: %MAVEN_HOME%
) else if exist "%USERPROFILE%\apache-maven-3.9.6\bin\mvn.cmd" (
    set MAVEN_HOME=%USERPROFILE%\apache-maven-3.9.6
    set PATH=%MAVEN_HOME%\bin;%PATH%
    echo Found Maven in: %MAVEN_HOME%
) else (
    echo Maven not found in common locations.
    echo.
    echo Please download Maven from: https://maven.apache.org/download.cgi
    echo Extract to C:\apache-maven-3.9.6 or C:\Program Files\Apache\maven
    echo Then run this script again.
    echo.
    pause
    exit /b 1
)

echo.
echo Downloading dependencies...
echo This may take several minutes depending on your internet connection.
echo.

REM Create .mvn directory structure
if not exist ".mvn\wrapper" mkdir ".mvn\wrapper"

REM Download Maven wrapper
echo Downloading Maven wrapper...
powershell -Command "& {[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12; Invoke-WebRequest -Uri 'https://repo.maven.apache.org/maven2/org/apache/maven/wrapper/maven-wrapper/3.2.0/maven-wrapper-3.2.0.jar' -OutFile '.mvn\wrapper\maven-wrapper.jar'}"

REM Download dependencies using Maven
echo.
echo Running Maven to download dependencies...
call mvn dependency:resolve -q

if %errorlevel% equ 0 (
    echo.
    echo ========================================
    echo    Dependencies downloaded successfully!
    echo ========================================
    echo.
    echo You can now:
    echo 1. Open NetBeans
    echo 2. Open this project
    echo 3. Clean and Build
    echo 4. Run the application
    echo.
) else (
    echo.
    echo ========================================
    echo    Error downloading dependencies
    echo ========================================
    echo.
    echo Please check your internet connection and try again.
    echo.
)

pause 