# COPY & PASTE: Install Java + Maven + Build

## For Windows PowerShell (as Administrator)

Run these commands one at a time:

### 1. Check if tools are already installed

```powershell
# Check Java
java -version

# Check Maven  
mvn -version
```

If both show version numbers, **skip to step 5 (Build)**.

### 2. Install Java 17

COPY THIS ENTIRE BLOCK AND PASTE:

```powershell
# Download Java 17
$JavaUrl = "https://github.com/adoptium/temurin17-binaries/releases/download/jdk-17.0.9%2B9/OpenJDK17U-jdk_x64_windows_hotspot_17.0.9_9.msi"
$JavaPath = "$env:TEMP\java-installer.msi"

Write-Host "Downloading Java 17..." -ForegroundColor Cyan
[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12
Invoke-WebRequest -Uri $JavaUrl -OutFile $JavaPath

Write-Host "Installing Java (check installer window)..." -ForegroundColor Cyan
& $JavaPath

Write-Host "Java installation started. Complete the installer, then return here." -ForegroundColor Yellow
Read-Host "Press Enter when Java installation is complete"
```

Then restart PowerShell.

### 3. Verify Java installed

```powershell
java -version
# Should show: openjdk version "17.0.9"
```

### 4. Install Maven

COPY THIS ENTIRE BLOCK AND PASTE:

```powershell
# Create tools directory
$ToolsDir = "C:\tools"
if (-not (Test-Path $ToolsDir)) {
    New-Item -ItemType Directory -Path $ToolsDir | Out-Null
}

# Download Maven
$MavenUrl = "https://dlcdn.apache.org/maven/maven-3/3.9.6/binaries/apache-maven-3.9.6-bin.zip"
$MavenPath = "$ToolsDir\maven.zip"
$MavenExtractPath = "$ToolsDir\maven"

Write-Host "Downloading Maven..." -ForegroundColor Cyan
[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12
Invoke-WebRequest -Uri $MavenUrl -OutFile $MavenPath -UseBasicParsing

Write-Host "Extracting Maven..." -ForegroundColor Cyan
Expand-Archive -Path $MavenPath -DestinationPath $ToolsDir -Force

# Rename if needed
if (Test-Path "$ToolsDir\apache-maven-3.9.6") {
    Rename-Item -Path "$ToolsDir\apache-maven-3.9.6" -NewName "maven" -Force
}

Write-Host "Maven extracted to: $MavenExtractPath" -ForegroundColor Green

# Add to PATH
$MavenBin = "$MavenExtractPath\bin"
$CurrentPath = [Environment]::GetEnvironmentVariable("PATH", "User")
if ($CurrentPath -notlike "*$MavenBin*") {
    [Environment]::SetEnvironmentVariable("PATH", "$CurrentPath;$MavenBin", "User")
    Write-Host "Added Maven to USER PATH" -ForegroundColor Green
}

# Also add to current session
$env:PATH = "$env:PATH;$MavenBin"
```

### 5. Verify Maven installed

```powershell
mvn -version
# Should show: Apache Maven 3.9.6
```

### 6. Build the JAR

COPY THIS ENTIRE BLOCK AND PASTE:

```powershell
# Navigate to project
cd "C:\Users\VDS\Downloads\y\HytaleEconomicEngine"

# Clean and build
Write-Host "Building Economic Engine..." -ForegroundColor Cyan
mvn clean package -DskipTests

# Check result
if ($LASTEXITCODE -eq 0) {
    Write-Host "`n✓ BUILD SUCCESSFUL!" -ForegroundColor Green
    Write-Host "JAR file: $(Get-Item target\economic-engine-1.0.0.jar | Select-Object FullName)" -ForegroundColor Green
} else {
    Write-Host "`n✗ BUILD FAILED" -ForegroundColor Red
}
```

### 7. Verify JAR

```powershell
# Go to project directory
cd "C:\Users\VDS\Downloads\y\HytaleEconomicEngine"

# Check JAR exists
ls target\economic-engine-1.0.0.jar

# See JAR contents
jar tf target\economic-engine-1.0.0.jar | Select-Object -First 20
```

---

## Expected Output When Successful

After step 6, you should see:

```
...
[INFO] BUILD SUCCESS
[INFO] Total time: 45.234 s
[INFO] Finished at: 2026-02-14T...
...

✓ BUILD SUCCESSFUL!
JAR file: target\economic-engine-1.0.0.jar
```

File size should be: **~5-10 MB**

---

## If Something Goes Wrong

### "Still can't find mvn after restart"

Run this to check PATH:

```powershell
$env:PATH -split ";" | Where-Object { $_ -like "*maven*" }
```

If empty, manually add to PATH:
```powershell
$MavenBin = "C:\tools\maven\bin"
[Environment]::SetEnvironmentVariable(
    "PATH", 
    "$([Environment]::GetEnvironmentVariable('PATH','User'));$MavenBin",
    "User"
)
# Restart PowerShell
```

### "Still can't find java after restart"

```powershell
java -version
# or
"C:\Program Files\Eclipse Adoptium\jdk-17.0.9+9\bin\java.exe" -version
```

If second works, add Java to PATH:
```powershell
[Environment]::SetEnvironmentVariable(
    "PATH",
    "$([Environment]::GetEnvironmentVariable('PATH','User'));C:\Program Files\Eclipse Adoptium\jdk-17.0.9+9\bin",
    "User"
)
```

### "Build fails with download errors"

Network issue. Try:
```powershell
# Clear Maven cache
rm -r ~\.m2 -Force

# Rebuild with debug
mvn clean package -DskipTests -X
```

---

## After Build: Deploy JAR

Once you have `economic-engine-1.0.0.jar`:

```powershell
# Copy to server
cp "C:\Users\VDS\Downloads\y\HytaleEconomicEngine\target\economic-engine-1.0.0.jar" `
   "C:\path\to\hytale\plugins\"

# Start server
# (Server will auto-initialize database and config)

# Verify in game
# /economy status
```

---

## One-Line Alternative (If You're Confident)

Save this as `build.ps1` and run `.\build.ps1`:

```powershell
# Run entire setup + build
$ToolsDir = "C:\tools"
if (-not (Test-Path "$ToolsDir\maven\bin\mvn.cmd")) {
    Write-Host "Installing Maven..."
    [Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12
    $null = New-Item -ItemType Directory -Path $ToolsDir -Force
    Invoke-WebRequest -Uri "https://dlcdn.apache.org/maven/maven-3/3.9.6/binaries/apache-maven-3.9.6-bin.zip" -OutFile "$ToolsDir\maven.zip"
    Expand-Archive -Path "$ToolsDir\maven.zip" -DestinationPath $ToolsDir -Force
    Rename-Item "$ToolsDir\apache-maven-3.9.6" "$ToolsDir\maven" -Force
    $env:PATH += ";$ToolsDir\maven\bin"
}
cd "C:\Users\VDS\Downloads\y\HytaleEconomicEngine"
mvn clean package -DskipTests
```

---

**✓ Ready!** Follow the steps above in order.

Should take **20-30 minutes total** (mostly downloading).
