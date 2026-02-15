# Auto-Setup and Build Script for Economic Engine
# Run with: powershell -ExecutionPolicy Bypass -File setup-and-build.ps1

param(
    [switch]$SkipJava = $false,
    [switch]$SkipMaven = $false,
    [switch]$AutoDownload = $false
)

$ErrorActionPreference = 'Continue'
$WarningPreference = 'SilentlyContinue'

Write-Host "`n╔════════════════════════════════════════════╗" -ForegroundColor Cyan
Write-Host "║   Economic Engine Build Setup & Compile    ║" -ForegroundColor Cyan
Write-Host "╚════════════════════════════════════════════╝`n" -ForegroundColor Cyan

# Functions
function Test-CommandExists {
    param([string]$command)
    $null = Get-Command $command -ErrorAction SilentlyContinue
    return $LASTEXITCODE -eq 0
}

function Get-JavaPath {
    $possiblePaths = @(
        "C:\Program Files\Eclipse Adoptium\jdk-17*\bin\java.exe",
        "C:\Program Files\OpenJDK\jdk-17*\bin\java.exe",
        "C:\tools\jdk-17*\bin\java.exe"
    )
    
    foreach ($path in $possiblePaths) {
        $found = Get-Item -Path $path -ErrorAction SilentlyContinue
        if ($found) {
            return $found.FullName
        }
    }
    return $null
}

# Check Java
Write-Host "Checking Java installation..." -ForegroundColor Yellow
if (Test-CommandExists "java") {
    $javaVer = java -version 2>&1 | Select-Object -First 1
    Write-Host "✓ Java found: $javaVer" -ForegroundColor Green
} else {
    $javaPath = Get-JavaPath
    if ($javaPath) {
        Write-Host "✓ Java found at: $javaPath" -ForegroundColor Green
        $env:PATH += ";$(Split-Path $javaPath)"
    } else {
        Write-Host "✗ Java NOT found" -ForegroundColor Red
        Write-Host "  Install from: https://adoptium.net/temurin/releases/" -ForegroundColor Magenta
        Write-Host "  Download: Temurin 17 JDK (Windows x64)" -ForegroundColor Magenta
        exit 1
    }
}

# Check Maven
Write-Host "`nChecking Maven installation..." -ForegroundColor Yellow
if (Test-CommandExists "mvn") {
    $mvnVer = mvn -version 2>&1 | Select-Object -First 1
    Write-Host "✓ Maven found: $mvnVer" -ForegroundColor Green
} else {
    Write-Host "✗ Maven NOT found" -ForegroundColor Red
    Write-Host "  Install from: https://maven.apache.org/download.cgi" -ForegroundColor Magenta
    Write-Host "  Download: apache-maven-3.x.x-bin.zip" -ForegroundColor Magenta
    Write-Host "  Extract and add bin/ to PATH" -ForegroundColor Magenta
    exit 1
}

# Navigate to project
Write-Host "`nNavigating to project directory..." -ForegroundColor Yellow
$projectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $projectRoot
Write-Host "✓ Project root: $projectRoot" -ForegroundColor Green

# Build
Write-Host "`n" -ForegroundColor Yellow
Write-Host "════════════════════════════════════════════" -ForegroundColor Yellow
Write-Host "Starting Maven Build..." -ForegroundColor Yellow
Write-Host "════════════════════════════════════════════" -ForegroundColor Yellow
Write-Host "`n"

mvn clean package -DskipTests

if ($LASTEXITCODE -eq 0) {
    Write-Host "`n" -ForegroundColor Green
    Write-Host "╔════════════════════════════════════════════╗" -ForegroundColor Green
    Write-Host "║     BUILD SUCCESSFUL!                      ║" -ForegroundColor Green
    Write-Host "║                                            ║" -ForegroundColor Green
    Write-Host "║  JAR: target/economic-engine-1.0.0.jar    ║" -ForegroundColor Green
    Write-Host "║                                            ║" -ForegroundColor Green
    Write-Host "║  Next: Copy JAR to plugins/ directory     ║" -ForegroundColor Green
    Write-Host "╚════════════════════════════════════════════╝" -ForegroundColor Green
    
    Write-Host "`nDeployment command:" -ForegroundColor Cyan
    Write-Host "  cp target/economic-engine-1.0.0.jar plugins/" -ForegroundColor White
} else {
    Write-Host "`n" -ForegroundColor Red
    Write-Host "╔════════════════════════════════════════════╗" -ForegroundColor Red
    Write-Host "║     BUILD FAILED                          ║" -ForegroundColor Red
    Write-Host "║                                            ║" -ForegroundColor Red
    Write-Host "║  See errors above for details.            ║" -ForegroundColor Red
    Write-Host "╚════════════════════════════════════════════╝" -ForegroundColor Red
    exit 1
}
