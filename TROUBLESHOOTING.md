# 🔧 Admin Troubleshooting Guide

Quick reference for diagnosing and fixing common issues.

## Issue: Plugin Won't Load

### Check 1: JAR File
```powershell
# Verify JAR exists and is readable
Get-Item "plugins/economic-engine-1.0.0.jar" -ErrorAction Stop
```

### Check 2: Java Support
```powershell
# Verify Java 11+
java -version  # Should show 11+
```

### Check 3: Server Log
```powershell
# Look for specific error
Get-Content hytale-server.log | Select-String "economic" -Context 3
```

### Check 4: JAR Integrity
```powershell
# Verify JAR structure
jar tf plugins/economic-engine-1.0.0.jar | Select-Object -First 20
# Should show: com/economicengine/... files
```

**Fix:** Copy fresh JAR file, restart server

---

## Issue: Database Locked

### SQLite Lock
```powershell
# View lock file
Get-Item "plugins/EconomicEngine/data.db-journal" -ErrorAction SilentlyContinue

# Remove lock (if server not running)
Remove-Item "plugins/EconomicEngine/data.db-journal" -Force

# Restart server
```

### MySQL Deadlock
```sql
-- Connect to MySQL
mysql -u root -p

-- Check for locks
SHOW PROCESSLIST;

-- Kill hanging connection
KILL CONNECTION <ID>;
FLUSH PRIVILEGES;

-- Verify recovery
SELECT COUNT(*) FROM information_schema.PROCESSLIST 
WHERE COMMAND != 'Sleep';
```

---

## Issue: Running Slowly

### 1. Check Memory Usage
```powershell
# Monitor Java process
Get-Process java | Select-Object ProcessName, @{N='Memory(MB)';E={$_.WorkingSet/1MB}}

# If >3000 MB, increase JVM:
java -Xmx4G -jar hytale-server.jar
```

### 2. Check Database Performance
```
In-game: /ecoadmin report performance

Look for:
- Stability calc: <50ms (good)
- Pricing calc: <20ms (good)
- Event batch: <100ms (good)
```

### 3. Reduce Territory Calculations
```yaml
# Edit config.yml
territory:
  stability-check-ticks: 2400  # Every 120 seconds instead of 60
```

### 4. Switch to SSD
```
Move database to SSD if on HDD:
plugins/EconomicEngine/data.db → /mnt/ssd/data.db
(Update config path)
```

---

## Issue: Economy Not Working

### Check 1: Plugin Status
```
In-game: /economy status

Must show:
✓ Economy System initialized
✓ Connected to database
✓ 20 commodities loaded
✓ Pricing engine active
```

### Check 2: Command Permissions
```yaml
# Verify in plugin.yml:
permissions:
  economic.*: Administrator only
  economic.use: Everyone
  economic.admin: Operator only
```

### Check 3: Database Tables
```sql
-- SQLite
sqlite3 plugins/EconomicEngine/data.db ".tables"
-- Should show: territories, commodities, convoys, etc.

-- MySQL
USE hytale_economy;
SHOW TABLES;
-- Should show: territories, commodities, convoys, etc.
```

**Fix:** Reload plugin with `/ecoadmin reload`

---

## Issue: Prices Not Changing

### Check 1: Price Engine Active
```
In-game: /economy status | Look for "Pricing Engine"
```

### Check 2: Supply/Demand Present
```
In-game: /economy market iron

Must show:
- Current supply: >0
- Current demand: >0
- Last 5 prices (should vary)
```

### Check 3: Event Processing
```
In-game: /ecoadmin report performance
Look for: "Event queue: X pending"
If stuck, restart: /ecoadmin reload
```

### Check 4: Database Integrity
```
In-game: /ecoadmin report database

Verify:
- Commodities table: 20 rows
- Price history: > 1000 rows  
- No NULL prices
```

**Fix:** Reset cache with `/ecoadmin reload` or reset engine with `/ecoadmin reset economy`

---

## Issue: Convoys Disappearing

### Check 1: Convoy Status
```
In-game: /trade list
Shows: All convoys with status

Status meanings:
- FORMING: Being prepared
- IN_TRANSIT: On route
- DELIVERED: Arrived successfully
- INTERCEPTED: Ambushed, partially lost
- LOST: Failed to arrive
```

### Check 2: Route Security
```
In-game: /territory info <x> <y>

Check security level:
<20: High risk zones (90% loss chance)
20-50: Dangerous (50% loss chance)
50-80: Moderate (10% loss chance)
>80: Safe routes
```

### Check 3: Database Records
```sql
-- SQLite
sqlite3 plugins/EconomicEngine/data.db \
  "SELECT COUNT(*) FROM convoys WHERE status='IN_TRANSIT';"

-- MySQL
SELECT COUNT(*) FROM convoys WHERE status='IN_TRANSIT';
```

**Fix:** Manually resolve with `/ecoadmin reset trades` if stuck

---

## Issue: High CPU Usage

### Check 1: Identify Bottleneck
```
In-game: /ecoadmin report performance

Identify which system is slow:
- Territory: Stability calculations
- Trade: Convoy processing
- Economy: Pricing updates
- Events: Batch processing
```

### Check 2: Scale Down Calculation Frequency
```yaml
# If Territory slow:
stability-check-ticks: 2400  # Reduce from 1200

# If Trade slow:
events:
  batch-interval-ms: 10000  # Reduce from 5000
```

### Check 3: Limit Territory Scope
```yaml
# Reduce active territories:
world:
  grid-width: 50   # From 100
  grid-height: 50  # From 100

# Or increase chunk processing:
territory:
  parallel-chunks: 4  # Process in parallel
```

### Check 4: Use Connection Pool Better
```yaml
database:
  connection-pool-size: 20
  # For 200 players: 20
  # For 500 players: 40
```

---

## Issue: Out of Memory

### Immediate Fix
```powershell
# Increase JVM heap (restart required)
java -Xmx6G -jar hytale-server.jar
# 2G = 200 players
# 4G = 500 players
# 6G+ = 1000+ players
```

### Identify Memory Leak
```
In-game: /ecoadmin report memory

Check:
- Commodity cache: X bytes
- Territory cache: X bytes
- Guild cache: X bytes
- Event queue: X pending

If growing over time = memory leak
```

### Release Cached Memory
```
In-game: /ecoadmin reload
# Reloads all caches from database
```

---

## Issue: Database Growing Too Large

### Check Database Size
```powershell
# SQLite
(Get-Item "plugins/EconomicEngine/data.db").Length / 1GB

# MySQL
USE hytale_economy;
SELECT SUM(data_length + index_length) / 1024 / 1024 / 1024 
FROM information_schema.tables;
```

### Reduce Growth Rate
```yaml
# Reduce price history retention:
economy:
  price-history-retention-days: 7  # Default: 30

# Disable detailed event logging:
events:
  detailed-logging: false

# Reduce backup frequency:
backup:
  frequency-minutes: 120  # Every 2 hours instead of hourly
```

### Archive Old Data
```sql
-- SQLite (quarterly archive)
CREATE TABLE commodities_archive_2026Q1 AS 
SELECT * FROM commodities 
WHERE recorded_date < '2026-04-01';

DELETE FROM commodities 
WHERE recorded_date < '2026-04-01';

-- Then archive .db file
```

---

## Issue: Fraud Detection False Positives

### Disable Overly Sensitive Detection
```yaml
anomaly-detection:
  duplication-alerts: false      # Too many false positives
  market-concentration-alert: 0.75  # Raise from 0.60
  wash-trading-threshold: 100    # Require 100 trades in 5min (was 50)
```

### Review Specific Alert
```
In-game: /ecoadmin report anomalies | grep <player_name>

Analyze:
- Pattern type: Duplication? Wash trading? Multi-account?
- Volume: Normal economic activity?
- Frequency: One time or repeated?
- Impact: Affecting market prices?
```

### Whitelist Normal Behavior
```
Create in config.yml:
anomaly-detection:
  whitelist-players:
    - "BotTrader123"  # Legitimate trading bot
    - "GoldMerchant"  # High volume is normal
```

---

## Emergency Procedures

### Complete System Reset
```
/ecoadmin reset complete
# WARNING: Wipes all data except database backups
# Backups preserved in: plugins/EconomicEngine/backups/
```

### Revert to Backup
```powershell
# Locate latest backup
Get-Item "plugins/EconomicEngine/backups/data-*.db" | Sort-Object LastWriteTime -Descending | Select-Object -First 1

# Restore (with server offline)
Copy-Item "plugins/EconomicEngine/backups/data-20260214-1300.db" `
         -Destination "plugins/EconomicEngine/data.db" -Force

# Restart server
```

### Suspend Economy (Maintenance)
```
In-game: /ecoadmin freeze all
# Disables all productions, trades, price updates
# Players still see data, nothing changes
```

### Resume Economy
```
In-game: /ecoadmin unfreeze all
```

---

## Quick Diagnostic Checklist

```powershell
# Run this command sequence for full diagnosis:

# 1. Plugin loaded?
Get-Item "plugins/economic-engine-1.0.0.jar"

# 2. Database exists?
Get-Item "plugins/EconomicEngine/data.db" -ErrorAction SilentlyContinue

# 3. Config present?
Get-Item "plugins/EconomicEngine/config.yml"

# 4. Last error?
Get-Content "hytale-server.log" | Select-String "ERROR" | Select-Object -Last 5

# 5. System health (in-game):
/ecoadmin report full

# 6. Database integrity (in-game):
/ecoadmin report database
```

---

## Contact Support

If issues persist:

1. **Collect data:**
   - Full output from: `/ecoadmin report full`
   - Last 100 lines of: `hytale-server.log`
   - Your: `plugins/EconomicEngine/config.yml`

2. **Note behavior:**
   - When did issue start?
   - What triggers it?
   - How often occurs?
   - Player count when issue appears?

3. **Include context:**
   - Server specs (RAM, CPU, Storage)
   - Player count
   - Number of territories
   - Database type (SQLite/MySQL)

---

**Last Updated:** Feb 14, 2026
