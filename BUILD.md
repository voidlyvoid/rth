# BUILD.md - Build Instructions

Quick reference for building the Economic Engine plugin.

## One-Command Build

```bash
mvn clean package
```

Output: `target/economic-engine-1.0.0.jar`

## Build Variants

### Development Build
```bash
mvn clean package -DskipTests
# Faster (skips unit tests)
# Still includes debug logging
```

### Production Build
```bash
mvn clean package -DskipTests -Denv=production
# Optimized, minimal logging
# Recommended for deployment
```

### With Full Testing
```bash
mvn clean test package
# Runs full test suite
# Slower but validates all systems
# Recommended before release
```

## Build Requirements

- Java 11+ (check with: `java -version`)
- Maven 3.6+ (check with: `mvn -version`)
- ~500MB free disk space for compilation

## Troubleshooting Builds

See INSTALL_GUIDE.md for detailed troubleshooting.

Quick fixes:
```bash
# Clear Maven cache
rm -rf ~/.m2/repository

# Rebuild
mvn clean install
mvn package

# Force update dependencies
mvn clean package -U
```

## Output

Build artifacts:
```
target/
├── economic-engine-1.0.0.jar (main artifact)
├── economic-engine-1.0.0-sources.jar (source code)
├── classes/ (compiled classes)
└── dependency/ (bundled dependencies)
```

Deploy: Copy `economic-engine-1.0.0.jar` to `plugins/` directory.

See README.md for full documentation.
