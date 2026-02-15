#!/usr/bin/env powershell

<#
.SYNOPSIS
    Automated build script for Hytale Economic Engine
    
.DESCRIPTION
    Downloads and installs Java and Maven, then builds the plugin JAR
    
.EXAMPLE
    powershell -ExecutionPolicy Bypass -File build.ps1
#>

[CmdletBinding()]
param()

$ErrorActionPreference = 'Stop'
$VerbosePreference = 'SilentlyContinue'

# Colors
$Colors = @{
    Success = 'Green'
    Error   = 'Red'
    Warning = 'Yellow'
    Info    = 'Cyan'
    Muted   = 'DarkGray'
}

function Write-Title {
    param([string]$Text)
    Write-Host "`n" -NoNewline
    Write-Host ("=" * 60) -ForegroundColor $Colors.Info
    Write-Host $Text -ForegroundColor $Colors.Info
    Write-Host ("=" * 60) -ForegroundColor $Colors.Info
    Write-Host ""
}

function Write-Status {
    param([string]$Text, [string]$Status = 'pending')
    
    $symbol = switch ($Status) {
        'ok'      { '✓' }
        'fail'    { '✗' }
        'pending' { '⏳' }
        'skip'    { '⊘' }
        default   { '•' }
    }
    
    $color = switch ($Status) {
        'ok'      { $Colors.Success }
        'fail'    { $Colors.Error }
        'pending' { $Colors.Warning }
        'skip'    { $Colors.Muted }
        default   { 'White' }
    }
    
    Write-Host "  $symbol " -ForegroundColor $color -NoNewline
    Write-Host $Text -ForegroundColor $color
}

function Test-CommandExists {
    param([string]$Command)
    $null = Get-Command $Command -ErrorAction SilentlyContinue
    return $?
}

function Find-JavaPath {
    $paths = @(
        "C:\Program Files\Eclipse Adoptium\jdk-17*\bin\java.exe",
        "C:\Program Files\Eclipse Adoptium\jdk-*\bin\java.exe",
        "C:\Program Files (x86)\Eclipse Adoptium\*\bin\java.exe",
        "C:\tools\jdk*\bin\java.exe"
    )
    
    foreach ($pattern in $paths) {
        $result = Get-Item -Path $pattern -ErrorAction SilentlyContinue | Select-Object -First 1
        if ($result) {
            return $result.FullName
        }
    }
    return $null
}

function Find-MavenPath {
    $paths = @(
        "C:\tools\maven\bin\mvn.cmd",
        "C:\Maven\bin\mvn.cmd",
        "C:\Program Files\Apache\maven\bin\mvn.cmd"
    )
    
    foreach ($path in $paths) {
        if (Test-Path $path) {
            return $path
        }
    }
    return $null
}

Write-Title "Hytale Economic Engine - Build System"

# ===== CHECK / INSTALL JAVA =====

Write-Host "STEP 1: Java Runtime" -ForegroundColor $Colors.Info
Write-Host ""

$javaCmd = Get-Command java -ErrorAction SilentlyContinue
if ($javaCmd) {
    Write-Status "Java detected in PATH" 'ok'
    $javaVer = & java -version 2>&1 | Select-Object -First 1
    Write-Host "       $javaVer" -ForegroundColor $Colors.Muted
} else {
    $javaPath = Find-JavaPath
    if ($javaPath) {
        Write-Status "Java found at: $javaPath" 'ok'
        $env:PATH += ";$(Split-Path $javaPath)"
    } else {
        Write-Status "Java NOT FOUND - Attempting download..." 'pending'
        
        try {
            $toolsDir = "C:\tools"
            if (-not (Test-Path $toolsDir)) {
                $null = New-Item -ItemType Directory -Path $toolsDir -Force
                Write-Status "Created directory: $toolsDir" 'ok'
            }
            
            $javaZip = "$toolsDir\jdk.zip"
            $javaUrl = "https://github.com/adoptium/temurin17-binaries/releases/download/jdk-17.0.8%2B7/OpenJDK17U-jdk_x64_windows_hotspot_17.0.8_7.zip"
            
            Write-Host "   Downloading Java 17 (silent)..." -ForegroundColor $Colors.Muted
            [Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12
            
            try {
                Invoke-WebRequest -Uri $javaUrl -OutFile $javaZip -UseBasicParsing -ErrorAction Stop
            } catch {
                Write-Host "   First URL failed, trying backup..." -ForegroundColor $Colors.Muted
                $javaUrl = "https://api.adoptopenjdk.net/v3/binary/latest/17/ga/windows/x64/jdk/hotspot/normal/adoptopenjdk"
                Invoke-WebRequest -Uri $javaUrl -OutFile $javaZip -UseBasicParsing -ErrorAction Stop
            }
            
            Write-Status "Download complete" 'ok'
            Write-Host "   Extracting..." -ForegroundColor $Colors.Muted
            
            Expand-Archive -Path $javaZip -DestinationPath $toolsDir -Force
            $null = Remove-Item $javaZip -Force
            
            $javaHome = Get-ChildItem $toolsDir -Filter "jdk-*" -Directory | Select-Object -First 1
            if ($javaHome) {
                Write-Status "Extracted to: $($javaHome.FullName)" 'ok'
                $env:PATH += ";$($javaHome.FullName)\bin"
                $env:JAVA_HOME = $javaHome.FullName
            }
        } catch {
            Write-Status "Java installation failed: $_" 'fail'
            Write-Host ""
            Write-Host "Manual installation required:" -ForegroundColor $Colors.Warning
            Write-Host "  1. Visit: https://adoptium.net/temurin/releases/" -ForegroundColor White
            Write-Host "  2. Download: Temurin 17 JDK (Windows x64)" -ForegroundColor White
            Write-Host "  3. Install and restart PowerShell" -ForegroundColor White
            Write-Host ""
            exit 1
        }
    }
}

# Verify Java works
try {
    $javaTest = & java -version 2>&1 | Select-Object -First 1
    Write-Status "Java verification: OK" 'ok'
} catch {
    Write-Status "Java not working" 'fail'
    exit 1
}

Write-Host ""

# ===== CHECK / INSTALL MAVEN =====

Write-Host "STEP 2: Apache Maven" -ForegroundColor $Colors.Info
Write-Host ""

$mvnCmd = Get-Command mvn -ErrorAction SilentlyContinue
if ($mvnCmd) {
    Write-Status "Maven detected in PATH" 'ok'
    $mvnVer = & mvn -version 2>&1 | Select-Object -First 1
    Write-Host "       $mvnVer" -ForegroundColor $Colors.Muted
} else {
    $mvnPath = Find-MavenPath
    if ($mvnPath) {
        Write-Status "Maven found at: $mvnPath" 'ok'
        $env:PATH += ";$(Split-Path $mvnPath)"
    } else {
        Write-Status "Maven NOT FOUND - Attempting download..." 'pending'
        
        try {
            $toolsDir = "C:\tools"
            if (-not (Test-Path $toolsDir)) {
                $null = New-Item -ItemType Directory -Path $toolsDir -Force
            }
            
            $mavenZip = "$toolsDir\maven.zip"
            $mavenUrl = "https://dlcdn.apache.org/maven/maven-3/3.9.6/binaries/apache-maven-3.9.6-bin.zip"
            
            Write-Host "   Downloading Maven 3.9.6 (silent)..." -ForegroundColor $Colors.Muted
            [Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12
            
            try {
                Invoke-WebRequest -Uri $mavenUrl -OutFile $mavenZip -UseBasicParsing -ErrorAction Stop
            } catch {
                Write-Host "   Primary URL failed" -ForegroundColor $Colors.Muted
                Write-Status "Maven download failed - network issue" 'fail'
                exit 1
            }
            
            Write-Status "Download complete" 'ok'
            Write-Host "   Extracting..." -ForegroundColor $Colors.Muted
            
            Expand-Archive -Path $mavenZip -DestinationPath $toolsDir -Force
            $null = Remove-Item $mavenZip -Force
            
            $mavenHome = Get-ChildItem $toolsDir -Filter "apache-maven-*" -Directory | Select-Object -First 1
            if ($mavenHome) {
                Write-Status "Extracted to: $($mavenHome.FullName)" 'ok'
                $env:PATH += ";$($mavenHome.FullName)\bin"
                $env:M2_HOME = $mavenHome.FullName
            }
        } catch {
            Write-Status "Maven installation failed: $_" 'fail'
            Write-Host ""
            Write-Host "Manual installation required:" -ForegroundColor $Colors.Warning
            Write-Host "  1. Visit: https://maven.apache.org/download.cgi" -ForegroundColor White
            Write-Host "  2. Download: apache-maven-3.9.6-bin.zip" -ForegroundColor White
            Write-Host "  3. Extract to C:\tools\maven" -ForegroundColor White
            Write-Host "  4. Add C:\tools\maven\bin to PATH" -ForegroundColor White
            Write-Host ""
            exit 1
        }
    }
}

# Verify Maven works
try {
    $mvnTest = & mvn -version 2>&1 | Select-Object -First 1
    Write-Status "Maven verification: OK" 'ok'
} catch {
    Write-Status "Maven not working" 'fail'
    exit 1
}

Write-Host ""

# ===== BUILD =====

Write-Title "Building Economic Engine JAR"

$projectDir = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $projectDir

Write-Host "Project Directory: $projectDir" -ForegroundColor $Colors.Muted
Write-Host ""

# Run Maven build
Write-Host "Running Maven build..." -ForegroundColor $Colors.Info
Write-Host ""

& mvn clean package -DskipTests

if ($LASTEXITCODE -eq 0) {
    Write-Host ""
    Write-Title "BUILD SUCCESSFUL"
    
    $jarFile = Get-Item -Path "target\economic-engine-1.0.0.jar" -ErrorAction SilentlyContinue
    if ($jarFile) {
        $size = [math]::Round($jarFile.Length / 1MB, 2)
        Write-Status "JAR File: $($jarFile.FullName)" 'ok'
        Write-Status "File Size: $size MB" 'ok'
        Write-Host ""
        Write-Host "Next steps:" -ForegroundColor $Colors.Info
        Write-Host "  1. Copy JAR to server plugins directory" -ForegroundColor White
        Write-Host "  2. Start Hytale server" -ForegroundColor White
        Write-Host "  3. Verify with: /economy status" -ForegroundColor $Colors.Success
    }
    exit 0
} else {
    Write-Title "BUILD FAILED"
    Write-Status "Maven returned error" 'fail'
    exit 1
}
