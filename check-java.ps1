Write-Host "========================================" -ForegroundColor Cyan
Write-Host "    Java Version Check & Build Helper" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Check Java installation
Write-Host "Checking Java installation..." -ForegroundColor Yellow
Write-Host ""

Write-Host "JAVA_HOME: $env:JAVA_HOME" -ForegroundColor Green
Write-Host ""

try {
    $javaVersion = & java -version 2>&1
    Write-Host "Java version:" -ForegroundColor Green
    $javaVersion | ForEach-Object { Write-Host "  $_" -ForegroundColor White }
    Write-Host ""
} catch {
    Write-Host "❌ Java not found or not in PATH" -ForegroundColor Red
}

try {
    $javacVersion = & javac -version 2>&1
    Write-Host "Java compiler version:" -ForegroundColor Green
    Write-Host "  $javacVersion" -ForegroundColor White
    Write-Host ""
} catch {
    Write-Host "❌ Java compiler not found" -ForegroundColor Red
}

try {
    $mvnVersion = & mvn -version 2>&1
    Write-Host "Maven version:" -ForegroundColor Green
    $mvnVersion | Select-Object -First 3 | ForEach-Object { Write-Host "  $_" -ForegroundColor White }
    Write-Host ""
} catch {
    Write-Host "❌ Maven not found or not in PATH" -ForegroundColor Red
}

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "    Building Project" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

Write-Host "Cleaning and building project..." -ForegroundColor Yellow

try {
    & mvn clean compile
    
    if ($LASTEXITCODE -eq 0) {
        Write-Host ""
        Write-Host "✅ Build successful!" -ForegroundColor Green
        Write-Host ""
        Write-Host "You can now run the application or tests." -ForegroundColor Green
    } else {
        Write-Host ""
        Write-Host "❌ Build failed!" -ForegroundColor Red
        Write-Host ""
        Write-Host "Possible solutions:" -ForegroundColor Yellow
        Write-Host "1. Make sure JAVA_HOME points to JDK 23" -ForegroundColor White
        Write-Host "2. Check if Maven is properly installed" -ForegroundColor White
        Write-Host "3. Try running: mvn clean compile -X" -ForegroundColor White
        Write-Host "4. Check pom.xml Java version configuration" -ForegroundColor White
    }
} catch {
    Write-Host "❌ Error running Maven: $_" -ForegroundColor Red
}

Write-Host ""
Read-Host "Press Enter to continue" 