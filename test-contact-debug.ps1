Write-Host "========================================" -ForegroundColor Cyan
Write-Host "    Contact Debug Test (PowerShell)" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Build project
Write-Host "Building project..." -ForegroundColor Yellow
& mvn clean compile

if ($LASTEXITCODE -ne 0) {
    Write-Host ""
    Write-Host "ERROR: Build failed!" -ForegroundColor Red
    Write-Host "Please check the error messages above." -ForegroundColor Red
    Read-Host "Press Enter to continue"
    exit 1
}

Write-Host ""
Write-Host "Build successful!" -ForegroundColor Green
Write-Host ""

# Check if logs directory exists
if (!(Test-Path "logs")) {
    New-Item -ItemType Directory -Name "logs"
    Write-Host "Created logs directory" -ForegroundColor Yellow
}

# Clear previous logs
if (Test-Path "logs\application.log") {
    Remove-Item "logs\application.log" -Force
    Write-Host "Cleared previous log file" -ForegroundColor Yellow
}

Write-Host "Starting Contact Debug Test..." -ForegroundColor Green
Write-Host "This will show detailed logs for contact processing" -ForegroundColor Green
Write-Host ""

# Run the test
try {
    & java -cp "target/classes;target/dependency/*" TestContactDebug
} catch {
    Write-Host "Error running test: $_" -ForegroundColor Red
}

Write-Host ""
Write-Host "Test completed." -ForegroundColor Green

# Show log file if it exists
if (Test-Path "logs\application.log") {
    Write-Host ""
    Write-Host "=== LOG FILE CONTENT ===" -ForegroundColor Cyan
    Get-Content "logs\application.log" | Select-Object -Last 20
}

Read-Host "Press Enter to continue" 