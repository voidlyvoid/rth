# Quick Build Instructions for Economic Engine

## Prerequisites Check

Your system is missing Java and/or Maven. This is required to build the plugin.

## Option 1: Install Tools & Build (5 minutes)

### Step 1: Install Java 17

**Windows (using WinGet):**
```powershell
# Open PowerShell as Administrator
winget install EclipseAdoptium.Temurin.17
```

**Alternative - Download Directly:**
1. Visit: https://adoptium.net/temurin/releases/
2. Download: `Temurin17-jdk_x64_windows_hotspot_17_*`  
3. Run installer (automatically adds to PATH)

### Step 2: Install Maven

**Windows (using WinGet):**
```powershell
winget install ApacheMaven.Maven
```

**Alternative - Manual:**
1. Visit: https://maven.apache.org/download.cgi
2. Download: `apache-maven-3.x.x-bin.zip`
3. Extract to: `C:\tools\` or similar
4. Add `C:\tools\apache-maven-3.x.x\bin` to Path:
   - Settings → System → Advanced System Settings → Environment Variables
   - User variables → PATH → New → Add Maven bin path
5. Restart PowerShell

### Step 3: Verify Installation

```powershell
java -version      # Should output Java 17+
mvn -version       # Should output Maven 3.6+
```

### Step 4: Build

```powershell
cd c:\Users\VDS\Downloads\y\HytaleEconomicEngine
mvn clean package -DskipTests
```

Output: `target/economic-engine-1.0.0.jar`

---

## Option 2: Docker Build (Automated, 2 minutes)

Create a `Dockerfile` in the project root:

```dockerfile
FROM maven:3.8-openjdk-17

WORKDIR /build
COPY . .

RUN mvn clean package -DskipTests

FROM alpine:latest
RUN mkdir -p /output
COPY --from=0 /build/target/economic-engine-1.0.0.jar /output/

CMD cp /output/economic-engine-1.0.0.jar /share/
```

Then build:
```powershell
# Install Docker Desktop (if not already)
# Then run:

docker build -t hytale-economy:1.0.0 .
docker run -v ${PWD}\target:/share hytale-economy:1.0.0
```

---

## Option 3: Online CI/CD Build

Push code to GitHub, then:

1. Create `.github/workflows/build.yml` with Maven build step
2. Download JAR from Releases automatically

Example workflow:
```yaml
name: Build
on: [push, pull_request]

jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v2
      - uses: actions/setup-java@v2
        with:
          java-version: '17'
      - run: mvn clean package -DskipTests
      - uses: actions/upload-artifact@v2
        with:
          name: economic-engine.jar
          path: target/economic-engine-1.0.0.jar
```

---

## Troubleshooting

### "mvn: command not found"
- Maven not installed or not in PATH
- Solution: Follow Option 1 steps above

### "Java not found"  
- Java not installed
- Solution: Download from https://adoptium.net/

### Build fails with "Cannot find symbol"
- Missing Hytale API dependency
- Solution: Download `hytale-server-api-0.1.0.jar` and install:
  ```powershell
  mvn install:install-file `
    -Dfile=path\to\hytale-server-api-0.1.0.jar `
    -DgroupId=com.hytale `
    -DartifactId=hytale-server-api `
    -Dversion=0.1.0 `
    -Dpackaging=jar
  ```

---

## Next Steps After Build

1. Copy JAR to server: `plugins/economic-engine-1.0.0.jar`
2. Start server (auto-initializes database)
3. Run: `/economy status`
4. Check config: `plugins/EconomicEngine/config.yml`

See INSTALL_GUIDE.md for full deployment instructions.

---

**Need help?** See INSTALL_GUIDE.md or BUILD.md for detailed instructions.
