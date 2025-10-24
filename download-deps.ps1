Write-Host "========================================" -ForegroundColor Green
Write-Host "    Downloading Maven Dependencies" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Green
Write-Host ""

# Check if Java is installed
try {
    $javaVersion = java -version 2>&1
    Write-Host "Java found: $($javaVersion[0])" -ForegroundColor Green
} catch {
    Write-Host "ERROR: Java is not installed or not in PATH" -ForegroundColor Red
    Write-Host "Please install Java 24 or higher" -ForegroundColor Red
    Read-Host "Press Enter to exit"
    exit 1
}

Write-Host "Checking for Maven..." -ForegroundColor Yellow

# Try to find Maven in common locations
$mavenHome = $null
$mavenLocations = @(
    "C:\Program Files\Apache\maven",
    "C:\apache-maven-3.9.6",
    "$env:USERPROFILE\apache-maven-3.9.6"
)

foreach ($location in $mavenLocations) {
    if (Test-Path "$location\bin\mvn.cmd") {
        $mavenHome = $location
        $env:PATH = "$location\bin;$env:PATH"
        Write-Host "Found Maven in: $mavenHome" -ForegroundColor Green
        break
    }
}

if (-not $mavenHome) {
    Write-Host "Maven not found in common locations." -ForegroundColor Red
    Write-Host ""
    Write-Host "Please download Maven from: https://maven.apache.org/download.cgi" -ForegroundColor Yellow
    Write-Host "Extract to C:\apache-maven-3.9.6 or C:\Program Files\Apache\maven" -ForegroundColor Yellow
    Write-Host "Then run this script again." -ForegroundColor Yellow
    Write-Host ""
    Read-Host "Press Enter to exit"
    exit 1
}

Write-Host ""
Write-Host "Downloading dependencies..." -ForegroundColor Yellow
Write-Host "This may take several minutes depending on your internet connection." -ForegroundColor Yellow
Write-Host ""

# Create .mvn directory structure
if (-not (Test-Path ".mvn\wrapper")) {
    New-Item -ItemType Directory -Path ".mvn\wrapper" -Force | Out-Null
}

# Download Maven wrapper
Write-Host "Downloading Maven wrapper..." -ForegroundColor Yellow
try {
    [Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12
    Invoke-WebRequest -Uri "https://repo.maven.apache.org/maven2/org/apache/maven/wrapper/maven-wrapper/3.2.0/maven-wrapper-3.2.0.jar" -OutFile ".mvn\wrapper\maven-wrapper.jar"
    Write-Host "Maven wrapper downloaded successfully" -ForegroundColor Green
} catch {
    Write-Host "Error downloading Maven wrapper: $($_.Exception.Message)" -ForegroundColor Red
    Read-Host "Press Enter to exit"
    exit 1
}

# Download dependencies using Maven
Write-Host ""
Write-Host "Running Maven to download dependencies..." -ForegroundColor Yellow
try {
    $result = & mvn dependency:resolve -q 2>&1
    if ($LASTEXITCODE -eq 0) {
        Write-Host ""
        Write-Host "========================================" -ForegroundColor Green
        Write-Host "    Dependencies downloaded successfully!" -ForegroundColor Green
        Write-Host "========================================" -ForegroundColor Green
        Write-Host ""
        Write-Host "You can now:" -ForegroundColor Yellow
        Write-Host "1. Open NetBeans" -ForegroundColor White
        Write-Host "2. Open this project" -ForegroundColor White
        Write-Host "3. Clean and Build" -ForegroundColor White
        Write-Host "4. Run the application" -ForegroundColor White
        Write-Host ""
    } else {
        throw "Maven command failed with exit code $LASTEXITCODE"
    }
} catch {
    Write-Host ""
    Write-Host "========================================" -ForegroundColor Red
    Write-Host "    Error downloading dependencies" -ForegroundColor Red
    Write-Host "========================================" -ForegroundColor Red
    Write-Host ""
    Write-Host "Error: $($_.Exception.Message)" -ForegroundColor Red
    Write-Host "Please check your internet connection and try again." -ForegroundColor Yellow
    Write-Host ""
}

Read-Host "Press Enter to exit" 