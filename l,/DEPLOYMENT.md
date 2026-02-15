# 🎮 Hytale Economic Engine - Deployment Guide

**Production-ready economic simulation plugin for Hytale servers**

> **JAR File:** `economic-engine-1.0.0.jar` (19 MB)  
> **Version:** 1.0.0 (Stable Release)  
> **Supports:** 200-500 concurrent players  
> **License:** Commercial (Marketplace-ready)

---

## ⚡ Quick Start (5 minutes)

### 1. Copy JAR
```powershell
# Copy to your Hytale server plugins directory
Copy-Item economic-engine-1.0.0.jar "C:\path\to\hytale\plugins\"
```

### 2. Start Server
```powershell
# Server auto-initializes database and configuration
cd C:\path\to\hytale
./hytale-server.exe
```

### 3. Verify Installation
```
# In-game command
/economy status

# Expected output:
# "Economy System v1.0.0 - Fully initialized"
# "Loaded 0 territories"
# "Connected to: SQLite"
# "20 commodities active"
```

### 4. Done! 🎉
- Database created automatically: `plugins/EconomicEngine/data.db`
- Configuration created: `plugins/EconomicEngine/config.yml`
- Server ready for economic gameplay

---

## 📦 Installation Details

### System Requirements
- **Java:** JDK 11+ (embedded in Hytale server)
- **Memory:** 2GB RAM minimum, 4GB recommended
- **Disk:** 1GB for SQLite (10GB for MySQL)
- **Hytale:** Server v0.1.0+

### Step-by-Step Install

**1. Verify Prerequisites**
```powershell
# Check Hytale is installed
Test-Path "C:\path\to\hytale\hytale-server.exe"

# Verify plugins directory exists
New-Item -Type Directory -Path "C:\path\to\hytale\plugins" -Force
```

**2. Deploy JAR**
```powershell
# Copy JAR file
Copy-Item economic-engine-1.0.0.jar "C:\path\to\hytale\plugins\"

# Verify
Get-Item "C:\path\to\hytale\plugins\economic-engine-1.0.0.jar"
```

**3. Initial Startup**
```powershell
# Start server (watch console for plugin initialization)
cd C:\path\to\hytale
./hytale-server.exe

# Look for:
# [INFO] Economic Engine fully initialized
# [INFO] Created database tables
# [INFO] Loaded default configuration
# [INFO] Registered 20 commodities
```

**4. Configure (Optional)**
```powershell
# Edit configuration while server running
notepad "plugins\EconomicEngine\config.yml"

# Reload plugin
# In-game: /ecoadmin reload
```

---

## 🎮 Usage Guide

### Player Commands

#### `/economy` - Market Data
```
/economy status
  → Shows economy health, inflation, recession status

/economy commodities
  → Lists all 20 commodities with current prices

/economy market <commodity>
  → Shows price history and trends for item
  
/economy holdings [player]
  → Shows your commodity inventory
```

#### `/territory` - Territory Management
```
/territory claim [x] [y]
  → Claim territory (costs gold, requires guild)

/territory info [x] [y]
  → Shows stability, owner, tax rate, infrastructure level

/territory status
  → Lists all your guild's territories
```

#### `/guild` - Guild System
```
/guild create <name>
  → Create new guild (requires 3 players)

/guild invite <player>
  → Invite player to guild

/guild treasury
  → Shows guild treasury balance

/guild members
  → Lists members and their roles

/guild rankings
  → Shows top 10 wealthiest guilds
```

#### `/trade` - Trading
```
/trade create <source_territory> <dest_territory> <commodity> <quantity>
  → Create trade convoy

/trade list
  → Shows active convoys you're tracking

/trade info <convoy_id>
  → Details on specific convoy
```

#### `/dashboard` - Admin Dashboard
```
/dashboard economy
  → Economic status overview

/dashboard territory
  → Territory stability map

/dashboard supply
  → Supply/demand by commodity

/dashboard guilds
  → Guild rankings and stats
```

#### `/ecoadmin` - Admin Tools
```
/ecoadmin status
  → Full system status report

/ecoadmin reload
  → Reload configuration from disk

/ecoadmin freeze <territory>
  → Temporarily disable territory production

/ecoadmin report <type>
  → Generate anomaly/fraud report

/ecoadmin reset [component]
  → Reset specific system
```

### Configuration

**Location:** `plugins/EconomicEngine/config.yml`

**Key Settings:**
```yaml
# Database choice
database:
  type: sqlite          # or: mysql
  # sqlite: zero config (auto)
  # mysql: requires host/user/password below

# Territory grid
world:
  grid-width: 100       # Number of territories X
  grid-height: 100      # Number of territories Y
  terrain-complexity: 5 # Visual variation

# Commodity settings
economy:
  commodities: 20       # Number of unique items
  demand-elasticity: 0.8  # Higher = more price responsive
  volatility-factor: 0.15 # Daily random fluctuation
  inflation: 0.02       # 2% inflation per day (capped at 5%)

# Territory rules
territory:
  stability-check-ticks: 1200  # Every 60 seconds
  min-stability-threshold: 20  # Rebellion risk below this
  infrastructure-max-tier: 10
  upgrade-cost-multiplier: 1.5

# Production economy
production:
  base-mining-rate: 10      # Units per hour
  workforce-engagement: 0.6 # % of players engaged
  upstream-dependency: true # Supply chains matter

# Trade system
trade:
  transport-cost-multiplier: 0.01  # Cost formula
  interception-base-rate: 0.05     # 5% chance
  partial-loss-enabled: true
  escort-mitigation: 0.3           # -30% interception per escort unit

# Events
events:
  batch-size: 100           # Events per batch
  batch-interval-ms: 5000   # Process every 5 seconds
  event-logging-async: true # Non-blocking DB writes

# Anti-exploit
anomaly-detection:
  enabled: true
  duplication-detection: true
  fraud-detection: true
  multi-account-detection: true
  market-concentration-alert: 0.60  # Alert if >60% owned
```

---

## 🐛 Troubleshooting & Debugging

### Installation Issues

#### "Plugin not loading"
```
Problem: JAR file appears to be ignored by server

Solution:
  1. Verify file in plugins directory:
     ls -la plugins/economic-engine-1.0.0.jar
  
  2. Check JAR is valid:
     jar tf plugins/economic-engine-1.0.0.jar | head -5
  
  3. Check server log for errors:
     Get-Content hytale-server.log | Select-String "economic"
  
  4. Ensure Java version 11+:
     java -version
  
  5. Restart server completely:
     Stop-Process -Name hytale-server
     Start-Process ./hytale-server.exe
```

#### "Database locked"
```
Problem: "error: database is locked" in console

Solution (SQLite):
  1. Stop server
  2. Remove lock file:
     rm plugins/EconomicEngine/data.db-journal
  3. Start server
  
Solution (MySQL):
  1. Connect to MySQL:
     mysql -u root -p
  
  2. Kill hanging transaction:
     SHOW PROCESSLIST;
     KILL CONNECTION_ID;
     FLUSH PRIVILEGES;

  3. Restart plugin:
     /ecoadmin reload
```

#### "Out of memory"
```
Problem: "java.lang.OutOfMemoryError: Java heap space"

Solution:
  1. Increase JVM heap:
     java -Xmx4G -jar hytale-server.jar
     (4G = 4 gigabytes, increase as needed)
  
  2. Check player count:
     /dashboard economy | Look for concurrent player count
  
  3. Verify database health:
     /ecoadmin report database
  
  Troubleshooting:
     - 200 players needs: 2GB
     - 500 players needs: 4GB
     - 1000 players needs: 6GB+
```

### Runtime Issues

#### "No database connection"
```
Problem: Economy commands return "Database connection failed"

Solution:
  1. Check database status:
     /ecoadmin status | grep -i database
  
  2. Verify database file exists:
     ls -la plugins/EconomicEngine/data.db
  
  3. Check MySQL config (if using):
     /ecoadmin report config | Show database section
  
  4. Test connection manually:
     cd plugins/EconomicEngine
     sqlite3 data.db "SELECT 1"  (for SQLite)
  
  5. Check logs:
     Get-Content hytale-server.log | Select-String "database"
```

#### "Slow territory calculations"
```
Problem: "Stability recalc taking 200ms" warnings

Solution:
  1. Reduce territory count:
     Edit config.yml:
     world:
       grid-width: 50
       grid-height: 50
  
  2. Increase recalc interval:
     stability-check-ticks: 2400  (every 2 minutes)
  
  3. Use faster disk:
     Move database to SSD
  
  4. Add database indexes:
     /ecoadmin report database-indexes
  
  5. Monitor performance:
     /dashboard economy | Check "Calculation time"
```

#### "Price stuck/not updating"
```
Problem: Commodity prices frozen at old values

Solution:
  1. Force cache refresh:
     /ecoadmin reload
  
  2. Check if economy engine running:
     /economy status | Verify "Pricing Engine"
  
  3. Examine price history:
     /economy market iron | Should show recent prices
  
  4. Reset economy (WARNING: loses history):
     /ecoadmin reset economy
     (Recommended: backup database first)
  
  5. Check logs for errors:
     Select-String "PricingEngine" hytale-server.log
```

#### "Convoys disappearing"
```
Problem: Trade convoys vanish without delivery/loss

Solution:
  1. Check convoy logs:
     /trade list | Filter by your guild
  
  2. Verify trade route security:
     /territory info [destination] | Check security level
  
  3. Inspect convoy details:
     /trade info <convoy_id>
     Look for: status, time_remaining, escort_strength
  
  4. Check for system errors:
     /ecoadmin report trades
  
  5. Investigate route interception:
     /ecoadmin report anomalies | Filter: convoys
```

### Diagnostic Commands

```
# Full system diagnosis
/ecoadmin report full

# Check for anomalies/fraud
/ecoadmin report anomalies

# Database table count
/ecoadmin report database

# Territory calculation performance
/ecoadmin report performance

# Player economic data
/ecoadmin report users

# Trade route analysis
/ecoadmin report trades

# Supply/demand metrics
/ecoadmin report supply

# Export data for analysis
/ecoadmin report export <format>  (json/csv)
```

### Log Analysis

**Log Location:** `logs/economic-engine.log`

**Common Patterns:**

```log
[ERROR] Database timeout
→ Problem: Database connections too slow
→ Fix: Increase connection pool (config.yml)

[WARN] Stability recalc: 250ms
→ Problem: Too many territories
→ Fix: Reduce grid size or increase interval

[ERROR] Price calc NaN
→ Problem: Invalid supply/demand data
→ Fix: /ecoadmin reset economy

[WARN] Convoy lost
→ Expected: Trade route interception
→ Normal: Happens 5% of time

[ERROR] Multi-account detected
→ Problem: Fraud attempt
→ Fix: /ecoadmin freeze <player>
```

---

## 🔧 Advanced Configuration

### MySQL Setup (For 500+ Players)

**1. Create Database**
```sql
CREATE DATABASE hytale_economy CHARACTER SET utf8mb4;
CREATE USER 'hytale_eco'@'localhost' IDENTIFIED BY 'secure_password_here';
GRANT ALL PRIVILEGES ON hytale_economy.* TO 'hytale_eco'@'localhost';
FLUSH PRIVILEGES;
```

**2. Configure Plugin**
```yaml
# plugins/EconomicEngine/config.yml
database:
  type: mysql
  mysql-host: localhost
  mysql-port: 3306
  mysql-database: hytale_economy
  mysql-user: hytale_eco
  mysql-password: secure_password_here
  connection-pool-size: 30
  connection-timeout-ms: 5000
```

**3. Restart Server**
```powershell
# Plugin auto-creates tables on first MySQL connection
/ecoadmin reload
```

### Performance Tuning

**For 200 Players:**
```yaml
world:
  grid-width: 100
  grid-height: 100
territory:
  stability-check-ticks: 1200  # 60 seconds
production:
  base-mining-rate: 10
events:
  batch-interval-ms: 5000
```

**For 500 Players:**
```yaml
world:
  grid-width: 150
  grid-height: 150
territory:
  stability-check-ticks: 2400  # 120 seconds (reduce frequency)
production:
  base-mining-rate: 15
economy:
  demand-elasticity: 0.9  # More responsive
events:
  batch-size: 200  # Larger batches
  batch-interval-ms: 3000  # More frequent processing
```

### Backup & Recovery

**Automatic Backups (SQLite)**
```powershell
# Located at:
plugins/EconomicEngine/backups/

# Backup schedule: Hourly
# Retention: 30 days (auto-delete older)
```

**Manual Backup (MySQL)**
```bash
# Full backup
mysqldump -u hytale_eco -p hytale_economy \
  --single-transaction \
  > backup-$(date +%Y%m%d).sql

# Restore backup
mysql -u hytale_eco -p hytale_economy \
  < backup-20260214.sql
```

---

## 📊 Monitoring

### Health Check Commands
```
# Every hour, run:
/ecoadmin status         # Overall health
/dashboard economy       # Economic metrics
/ecoadmin report anomalies  # Fraud check
```

### Key Metrics to Watch
- **Stability:** Should trend 50-70 in healthy territories
- **Price Volatility:** <50% spikes normal, >100% investigate
- **Player Activity:** Correlates with prices, stability
- **Database Size:** SQLite grows ~10MB per 100 territories
- **Event Queue:** Should process <5000 events per batch

---

## 💬 Support & Help

**Documentation Files:**
- `README.md` - This file
- `docs/TECHNICAL_WHITEPAPER.md` - Architecture & formulas
- `docs/CONFIG_REFERENCE.md` - All parameters explained
- `docs/ADMIN_MANUAL.md` - Admin procedures
- `docs/ECONOMICS_GUIDE.md` - Game theory & strategy

**Getting Support:**
1. Check `TROUBLESHOOTING` section above
2. Review admin manual: `docs/ADMIN_MANUAL.md`
3. Check logs: `logs/economic-engine.log`
4. Run diagnostics: `/ecoadmin report full`

**Reporting Issues:**
Provide:
- Server version
- Player count
- Full error message
- Steps to reproduce
- Log file excerpt

---

## 🚀 Deployment Checklist

- [ ] JAR copied to plugins directory
- [ ] Server started without errors
- [ ] `/economy status` returns success
- [ ] Database created (SQLite) or connected (MySQL)
- [ ] Configuration file exists
- [ ] First 20 commodities initialized
- [ ] Player commands working
- [ ] Admin commands working
- [ ] Backup system active
- [ ] Monitoring enabled

---

## ✅ What's Included

✓ 19MB JAR with all dependencies bundled
✓ Zero external downloads needed
✓ SQLite database (automatic)
✓ MySQL support (optional)
✓ YAML configuration
✓ 6 command sets
✓ Admin dashboard
✓ Anti-exploit system
✓ Automatic backups
✓ Complete documentation

---

**Version 1.0.0 - Release Date: Feb 14, 2026**

Ready to deploy! Place JAR in plugins directory and start server. Database and configuration auto-create on startup.

For detailed system architecture, see: `docs/TECHNICAL_WHITEPAPER.md`
