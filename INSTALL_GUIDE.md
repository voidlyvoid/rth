# Installation & Build Guide

Complete instructions for building and deploying the Economic Engine plugin.

## System Requirements

### Minimum
- **Java:** JDK 11 or higher
- **RAM:** 2GB minimum
- **Disk:** 1GB for SQLite DB + plugin jar
- **Hytale:** Server v0.1.0+

### Recommended
- **Java:** JDK 17+
- **RAM:** 4GB+ 
- **Disk:** 5GB SSD (faster DB)
- **Database:** MySQL 8.0+ (for 500+ players)
- **Network:** Gigabit connection (for 200+ players)

## Build Instructions

### Prerequisites

1. **Install JDK 11+**
   ```bash
   # macOS
   brew install openjdk@17
   
   # Ubuntu/Debian
   sudo apt-get install openjdk-17-jdk
   
   # Windows
   # Download from oracle.com or adoptium.net
   ```

2. **Install Maven**
   ```bash
   # macOS
   brew install maven
   
   # Ubuntu/Debian
   sudo apt-get install maven
   
   # Windows
   # Download from maven.apache.org
   ```

3. **Verify Installation**
   ```bash
   java -version    # Should show 11+
   mvn -version     # Should show 3.6+
   ```

### Building from Source

```bash
# 1. Clone repository (or download source)
git clone <repository-url>
cd HytaleEconomicEngine

# 2. Build with Maven
mvn clean package

# Output: target/economic-engine-1.0.0.jar

# 3. (Optional) Build with source available
mvn package -DskipTests    # Faster (skips tests)

# 4. (Optional) Build for specific Java version
mvn package -DjavaVersion=11
```

### Troubleshooting Build Issues

**Issue: `[ERROR] COMPILATION ERROR`**
```
Solution:
  1. Ensure JDK 11+ installed: java -version
  2. Clear cache: mvn clean
  3. Rebuild: mvn package
```

**Issue: `[ERROR] Missing spring-plugin-core JAR`**
```
Solution:
  Maven might not have downloaded dependencies.
  
  On first build:
  1. mvn clean install
     (Downloads all dependencies)
  2. mvn package
```

**Issue: `[ERROR] Cannot find symbol: class Server`**
```
Solution:
  Hytale API jar not in local repository.
  
  Install Hytale API JAR:
  1. Place hytale-server-api-0.1.0.jar in project root
  2. mvn install:install-file \
       -Dfile=hytale-server-api-0.1.0.jar \
       -DgroupId=com.hytale \
       -DartifactId=hytale-server-api \
       -Dversion=0.1.0 \
       -Dpackaging=jar
  3. mvn package
```

## Installation Steps

### 1. Prepare Server Directory

```bash
# Create plugin directory (if not exists)
mkdir -p /path/to/hytale/plugins/

# Create Economic Engine data directory
mkdir -p /path/to/hytale/plugins/EconomicEngine/
```

### 2. Deploy JAR

```bash
# Copy compiled jar to plugins directory
cp target/economic-engine-1.0.0.jar /path/to/hytale/plugins/

# Verify file
ls -la /path/to/hytale/plugins/economic-engine-1.0.0.jar
```

### 3. Initialize Configuration

**First Start (Auto-Generate):**
```bash
# Start server (will create default config)
cd /path/to/hytale
./hytale-server.sh

# Watch console output:
# [INFO] Economic Engine fully initialized
# [INFO] Loaded 0 territories
# [INFO] Created default configuration file
# [INFO] All database tables created/verified
```

**Verify Installation:**
Check that these files created:
```
plugins/EconomicEngine/
├── config.yml
├── data.db (SQLite)
└── backups/
```

### 4. Configure (Optional)

Edit `plugins/EconomicEngine/config.yml`:

```bash
# Edit config
nano plugins/EconomicEngine/config.yml

# Or via your editor
# Change database type, grid size, etc.

# Save and reload
# Server must be running, then:
/ecoadmin reload
```

### 5. Verify Initialization

In-game commands:

```bash
# Check economy status
/economy status

# Should respond with initialized message
# "Economy System - v1.0.0"

# List commodities
/economy commodities
# Should show 20 commodities

# Check admin can see tools
/ecoadmin report
# Should generate report
```

## Database Setup

### SQLite (Default)

No setup required! Database auto-initializes.

- **Location:** `plugins/EconomicEngine/data.db`
- **Backups:** `plugins/EconomicEngine/backups/`
- **Management:** No credentials needed

### MySQL Setup

If migrating to MySQL for production:

**1. Create Database**
```sql
CREATE DATABASE hytale_economy CHARACTER SET utf8mb4;

CREATE USER 'hytale_economy'@'localhost' IDENTIFIED BY 'strong_password';

GRANT ALL PRIVILEGES ON hytale_economy.* TO 'hytale_economy'@'localhost';

FLUSH PRIVILEGES;
```

**2. Configure Plugin**

Edit `plugins/EconomicEngine/config.yml`:
```yaml
database:
  type: mysql
  mysql-host: localhost
  mysql-port: 3306
  mysql-database: hytale_economy
  mysql-user: hytale_economy
  mysql-password: strong_password
  connection-pool-size: 20
```

**3. Migrate Data (Optional)**

If migrating from SQLite:
```bash
# Export SQLite
sqlite3 data.db ".dump" > export.sql

# Import to MySQL
mysql -u hytale_economy -p hytale_economy < export.sql
```

**4. Restart Server**
```bash
./hytale-server.sh
# Plugin detects MySQL, auto-creates tables
```

### High-Performance MySQL Settings

For 500+ players, optimize:

```sql
-- my.cnf or my.ini

[mysqld]
# Connection pool
max_connections=500
max_allowed_packet=64M

# Query optimization
query_cache_size=64M
query_cache_type=1

# Table optimization
table_open_cache=4000
key_buffer_size=256M

# InnoDB (default)
innodb_buffer_pool_size=2G
innodb_flush_method=O_DIRECT
innodb_log_file_size=512M

# Replication backup
binlog_format=MIXED
log_bin=mysql-bin
expire_logs_days=30
```

## Creating Backups

### SQLite Backup

**Automatic (Hourly):**
- Backups in: `plugins/EconomicEngine/backups/`
- Auto-delete: 30 days
- No manual action needed

**Manual Backup:**
```bash
# Stop server
kill -TERM <hytale_pid>

# Wait for graceful shutdown (30 seconds)

# Copy database
cp plugins/EconomicEngine/data.db \
   backups/data-backup-$(date +%Y%m%d-%H%M%S).db

# Start server
./hytale-server.sh
```

### MySQL Backup

**Full Backup:**
```bash
mysqldump -u hytale_economy -p hytale_economy \
  --single-transaction \
  --lock-tables=false \
  > backup-$(date +%Y%m%d-%H%M%S).sql
```

**Incremental Backup (Binary Logs):**
```bash
# Enable in my.cnf, then:
mysqlbinlog mysql-bin.000001 mysql-bin.000002 \
  | gzip > backup-incremental.sql.gz
```

**Automated Backup Script:**
```bash
#!/bin/bash
# backup.sh - Run daily via cron

DATE=$(date +%Y%m%d-%H%M%S)
BACKUP_DIR=/backups/hytale-economy/
RETENTION=30  # days

mkdir -p $BACKUP_DIR

# MySQL backup
mysqldump -u hytale_economy -p$DB_PASS hytale_economy \
  > $BACKUP_DIR/economy-$DATE.sql

# Compress
gzip $BACKUP_DIR/economy-$DATE.sql

# Delete old backups
find $BACKUP_DIR -name "economy-*.sql.gz" -mtime +$RETENTION -delete

echo "Backup completed: $BACKUP_DIR/economy-$DATE.sql.gz"
```

**Cron Entry:**
```bash
0 2 * * * /home/hytale/backup.sh
# Runs daily at 2 AM
```

## Server Configuration

### Startup Script Example

Create `start-hytale.sh`:

```bash
#!/bin/bash

# Hytale Server with Economic Engine

JAVA=java
JVM_ARGS="-Xms2G -Xmx4G -XX:+UseG1GC -XX:MaxGCPauseMillis=200"
SERVER_JAR=hytale-server.jar

echo "[$(date)] Starting Hytale with Economic Engine..."
$JAVA $JVM_ARGS -jar $SERVER_JAR nogui

echo "[$(date)] Server stopped"
```

Make executable:
```bash
chmod +x start-hytale.sh
./start-hytale.sh
```

### Systemd Service (Linux)

Create `/etc/systemd/system/hytale.service`:

```ini
[Unit]
Description=Hytale Server with Economic Engine
After=network.target

[Service]
Type=simple
WorkingDirectory=/opt/hytale/
ExecStart=/opt/hytale/start-hytale.sh
Restart=always
RestartSec=10s
User=hytale
StandardOutput=journal
StandardError=journal

[Install]
WantedBy=multi-user.target
```

Enable and start:
```bash
sudo systemctl enable hytale
sudo systemctl start hytale
sudo systemctl status hytale

# View logs
journalctl -u hytale -f
```

## Performance Tuning

### JVM Heap Size

For player count estimate:

```
200 players:  -Xmx2G
300 players:  -Xmx3G
500 players:  -Xmx4G
700 players:  -Xmx6G
1000 players: -Xmx8G
```

**Startup command:**
```bash
java -Xms2G -Xmx4G -XX:+UseG1GC -jar hytale-server.jar
```

### Database Connection Pool

In `config.yml`:

```yaml
database:
  connection-pool-size: 20  # Default for 500 players
  # For 1000 players: use 40
```

### Event Batch Processing

In `config.yml` (future feature):

```yaml
events:
  batch-size: 100         # Events per batch (larger = less frequent batches)
  batch-interval-ms: 5000 # Process every 5 seconds
```

## Troubleshooting Installation

### Issue: Plugin not loading

**Error:** `[WARN] Plugin not found: EconomicEngine`

```
Solution:
  1. Verify jar in: plugins/economic-engine-1.0.0.jar
  2. Check plugin.yml inside jar:
     jar tf plugins/economic-engine-1.0.0.jar | grep plugin.yml
  3. Check Java version: java -version (need 11+)
  4. Check server log for other errors
```

### Issue: Database locked

**Error:** `[ERROR] Database is locked`

```
Solution (SQLite):
  1. Stop server
  2. rm plugins/EconomicEngine/data.db-journal
  3. Start server

Solution (MySQL):
  1. Check process list: SHOW PROCESSLIST;
  2. Kill hanging transaction
  3. Restart connection
```

### Issue: Out of memory

**Error:** `java.lang.OutOfMemoryError: Java heap space`

```
Solution:
  1. Increase -Xmx: java -Xmx6G -jar hytale-server.jar
  2. Check for memory leak: use JProfiler
  3. Reduce player cap temporarily
  4. Report to support@economicengine.dev
```

### Issue: Slow territory calculation

**Error:** `[WARN] Stability recalc taking 200ms`

```
Solution:
  1. Reduce territory count (fewer grids)
  2. Increase recalc interval: stability-check-interval-ticks: 2400
  3. Add database indexes:
     CREATE INDEX idx_territory_owner ON territories(owner_guild_id);
  4. Use faster disk (SSD instead of HDD)
  5. Monitor CPU usage: top, htop, Task Manager
```

## Support & Updates

**Check Version:**
```bash
grep version pom.xml | head -1
# Output: <version>1.0.0</version>
```

**Update to New Version:**
```bash
# 1. Download new version
# 2. Stop server
# 3. Backup database
cp plugins/EconomicEngine/data.db data.db.backup

# 4. Replace jar
cp economic-engine-1.0.1.jar plugins/economic-engine-1.0.1.jar
rm plugins/economic-engine-1.0.0.jar

# 5. Start server (auto-migrates schema if needed)
./hytale-server.sh
```

**Getting Help:**
- Discord: discord.gg/economicengine
- Email: support@economicengine.dev
- GitHub Issues: github.com/economicengine/issues

---

**Installation Complete!** Your Hytale server is now running the Persistent Economic Civilization Engine.

Verify with: `/economy status`
