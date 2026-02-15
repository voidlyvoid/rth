# Admin Manual

Complete guide for server administrators managing the Economic Engine.

## Quick Start for Admins

### Essential Commands

```bash
# Check economy status
/ecodash economy

# View all territories
/ecodash territory

# View suspicious activity
/ecoadmin anomalies

# Generate full report
/ecoadmin report
```

### Daily Admin Tasks

**Morning Server Check (5 min):**
```bash
/ecodash economy          # Check for crashes/issues
/ecodash guilds           # Verify guilds exist
/ecodash territory        # Look for instability hotspots
```

**Incident Response:**
```bash
# Suspected fraud
/ecoadmin anomalies

# Freeze suspicious commodity
/ecoadmin freeze 5        # Commodity ID 5

# Suspend guild (temporary)
/ecoadmin suspend "RogueGuild"

# Audit transactions
/ecoadmin audit "SuspectedGuild"
```

## Territory Management

### Understanding Territory Status

```
Territory (5, 10):
├─ Owner: Blue Company (Guild 3)
├─ Stability: 65% (MEDIUM)
├─ Security: 45% (LOW)
├─ Infrastructure: Tier 5 (1.6x production)
├─ Tax Rate: 15%
├─ Production: +25% bonus due to tier
├─ Conflict: PEACE
└─ Rebellion Risk: 5%
```

### Intervention: Unstable Territory

**Signs of Instability:**
- Stability drops below 50
- Rebellion risk displays
- Production warnings
- Guild announces evacuation

**What's Happening:**
```
Stability calculation shows:
  - Low player activity (-20 points)
  - 5 PvP deaths in past 24h (-2.5 points)
  - Tax rate 25% (too high) (-10 points)
  - Infrastructure only tier 2 (-5 points)
= Net -37.5 = Stability 62.5 (MEDIUM - not critical yet)
```

**Admin Response (Optional):**
- No intervention needed initially (systems self-regulate)
- If guild abandoned, `/ecoadmin reset <territory>` releases ownership
- If guild griefing, `/ecoadmin investigate <guild>`

### Territory Rebellion

**Rebellion Event:**
```
[REBELLION] Territory (10, 15) uprising! Guild 7 lost control.
Rebellion mobs spawning in territory.
Production halted.
Tax income: $0/min.
```

**What's Happening:**
- Stability fell below 20
- Daily rebellion roll triggered
- Mobs spawn, attack infrastructure
- Players can suppress rebellion (combat)

**Guild Recovery Options:**
1. **Military:** Kill rebellion mobs, then claim territory again
2. **Payment:** Pay NPC warlord 5,000 currency to suppress (future feature)
3. **Bureaucratic:** Wait 6 hours for automatic recovery (slow)

**Admin Assistance:**
- `/ecoadmin boost <territory>` - temporary stability boost (+20, 1 hour)
- `/ecoadmin release <territory>` - remove from rebellion state
- Should be rare interference only

### Territory Capture Warfare

**Military Conquest Scenario:**
```
Red Raiders (Guild 5) attacks Blue Company (Guild 3) Territory (5,10):

Hour 1: Red kills 20 defenders
  → Blue Territory stability: 65 - 10 = 55

Hour 2: Red destroys bridge (infrastructure)
  → Blue Territory stability: 55 - 15 = 40

Hour 3: Red launches sabotage convoy interceptions
  → Supply chain disrupted
  → Stability: 40 - 15 = 25

Hour 6: Stability < 20, territory becomes capturable
  → Red executes claim command
  → Territory now owned by Red Raiders

Blue Company loses all tax revenue, infrastructure remains (damaged).
Red must rebuild to functional status.
```

**Admin Monitoring:**
- `/ecodash territory` shows color-coded stability heatmap
- Flag territories declining rapidly
- Monitor for coordinated guild warfare (normal) vs griefing (ban-worthy)

## Guild Management

### Monitoring Guilds

```bash
# List top 10 wealthiest
/guild wealth

# Get guild info
/guild info "CompanyName"

# Check members
/guild members "CompanyName"

# View member roles
# (built-in command shows roles automatically)
```

### Guild Structure Audit

When investigating a guild:

```bash
#1. Check treasury
/ecoadmin audit "SuspectedGuild"
  → Look for:
    - Sudden money spikes (possible exploit)
    - Circular trades (A→B, B→A, repeat)
    - Transactions to known bots

#2. Check members
/guild members "SuspectedGuild"
  → Look for:
    - Accounts created same day
    - Related usernames (xyz_1, xyz_2, xyz_3)
    - IP address clustering

#3. Check territory control
/territory info <all territories>
  → Look for:
    - Over-concentration of resources
    - Perfect infrastructure everywhere (impossible progression)
    - Taxes >40% (guild draining territory)

#4. Check trade patterns
/ecoadmin anomalies
  → System auto-flags if serious
```

### Fraud Investigation: Multi-Accounting

**Scenario: Player "XYZ" runs three accounts**

System detects:
```
[ANOMALY] MEDIUM: Multi-account fraud suspected
Target: XYZ_1, XYZ_2, XYZ_3
Description: 3 accounts from same IP pooling resources
```

**Investigation Steps:**

1. Confirm IPs match
   ```bash
   /ecoadmin audit XYZ_Guild
   # Check transaction log for inter-account transfers
   ```

2. Review transfer patterns
   ```
   XYZ_1 mine 100 iron ore → transfer to XYZ_2
   XYZ_2 smelt → XYZ_3
   XYZ_3 sell for profit
   ```

3. Decide penalty:
   - **Minor violation:** Warning + 20% treasury deduction
   - **Moderate violation:** Guild suspense 1 week + rollback of suspicious trades
   - **Major violation:** Guild dissolved, accounts banned, items seized

**Command:**
```bash
/ecoadmin suspend XYZ_Guild     # Freeze trading
/ecoadmin rollback xyz_trans_1  # Reverse specific transaction
/ecoadmin audit XYZ_Guild       # Full investigation report
```

### Handling Economic Monopolies

**Scenario: "Steel Cartel" owns 75% of steel supply**

Detection:
```
[ANOMALY] HIGH: Market concentration
Commodity: Steel (ID 3)
Dominant Player: Steel Cartel (Guild 8)
Ownership: 75% of global supply
Risk: Price fixing, supply starvation
```

**Response:**
1. **Monitor closely** - Watch prices for manipulation
2. **Increase volatility** - Market naturally destabilizes monopolies
3. **Encourage competition** - Promote new guilds, lower production costs
4. **If price gouging:**
   - Hard cap on price: `/ecoadmin price-cap Steel 100`
   - Temporary supply boost: `/ecoadmin boost-commodity Steel 1000 units`
   - Freeze trading: `/ecoadmin freeze 3`

## Economic Crises Management

### Deflation Crisis

**Symptoms:**
- Market prices dropping rapidly
- Guilds hoarding currency (not spending)
- Production slowing
- Players complaining of "no value"

**Root Causes:**
- Too much ore being mined (supply glut)
- War ended, demand collapsed
- Guild dissolved, dumped stock on market

**Economic Response (Let Market Self-Correct):**
- Supply glut naturally increases scarcity factor
- Players stop overproduction
- Market prices stabilize in ~1 day

**Admin Intervention (Only if severe):**
```bash
# Reduce supply of commodity
/ecoadmin adjust-supply Iron-Ore -500 units
# (Removes 500 units from global supply)

# Trigger war demand
/ecoadmin declare-war <region_A> <region_B>
# (Increases weapon/armor demand 1.5x for 1 hour)

# Monitor recovery
/ecodash economy
```

### Inflation Crisis

**Symptoms:**
- All prices rising rapidly
- Guilds struggling to afford upgrades
- New players unable to compete
- Daily inflation > 1%

**Root Causes:**
- Currency generation too fast
- War demand inflating all commodities
- Production lagging currency growth

**Economic Response:**
- Inflation naturally caps at 5% (configurable check)
- Player base naturally reduces consumption
- Market rebalances over days

**Admin Intervention:**
```bash
# Check inflation rate
/ecodash economy
# Look for "Inflation Rate: X%"

# Reduce money supply
/ecoadmin tax-all-guilds 5%
# (Removes 5% of all treasuries to currency sink)

# Ban high inflation commodities temporarily
/ecoadmin price-cap Iron-Ingot 45
```

### Supply Chain Collapse

**Scenario: Major mine destroyed in war, iron ore production -90%**

Effects:
```
Hour 0: Iron ore production drops 90%
Hour 1: Iron ore price spikes 150%
Hour 2: Iron ingot production limited (no raw material)
Hour 4: Steel production halts (no ingots)
Hour 6: Weapon production impossible
Hour 8: War grinds to halt (no arms available)
```

**What Admin Should Do:**
Nothing initially. Let players respond:
- Guilds invest in alternative ore sources
- Users occupy new mines
- Prices rise, encouraging investment elsewhere
- Economy self-corrects in 1-2 days

**If Merchant Guild Refuses to Reopen:**
```bash
# Check territorial control
/territory info <mine_location>

# If guild not producing, issue warning:
# "Territory 5 must restore 50% production within 24hr or ownership reverts"

# After 24hr if still idle:
/ecoadmin reset-territory 5
# (Reverts to unclaimed, allows new guild to claim)
```

**If Players Demand Speed:**
- Offer admin-spawned ore as temporary bridge
- Cost: High (forces investment in new source)
- Duration: 24 hours max
- Command: `/ecoadmin supply-ore 1000`

## Performance Monitoring

### Performance Metrics

```bash
# Check current load
/ecoadmin metrics

# Shows:
Total Territories: 2,400
Active Guilds: 187
Active Convoys: 42
Price Recalc: 18ms (NORMAL)
Event Queue: 23 events (NORMAL)
Database Size: 850MB
Last Backup: 2 hours ago
```

### Performance Degradation Signs

| Signal | Meaning | Action |
|--------|---------|--------|
| Price Recalc > 100ms | Slow market | Check DB indexes, reduce symbols |
| Event Queue > 500 | Processing lag | Reduce event frequency, add threads |
| DB Size > 5GB | Storage full | Archive old transaction logs |
| Players report lag spikes | System overload | Analyze CPU usage, reduce calcs |

### Database Maintenance

**Daily (Auto):**
- Backup to `/backups/economic-engine-DATE.sql`
- Cleanup old anomaly records >30 days
- Vacuum database (optimize)

**Weekly (Manual):**
```bash
# Full backup (external)
mysqldump -u root -p hytale_economy > backup-DATE.sql

# Analyze tables for optimization
ANALYZE TABLE territories;
ANALYZE TABLE guilds;
ANALYZE TABLE transaction_log;
```

**Monthly (Maintenance):**
```bash
# Archive old transactions (>90 days)
# Keep last 30 days in main table
DELETE FROM transaction_log WHERE timestamp < (now() - 90 days);

# Rebuild indexes
OPTIMIZE TABLE transaction_log;

# Check integrity
CHECK TABLE commodities;
```

## Backup & Disaster Recovery

### Backup Strategy

**Automatic Backups (Hourly):** 
```sql
Located in: plugins/EconomicEngine/backups/
Archive: Deleted after 30 days
```

**Manual Backup:**
```bash
# Before major updates
/ecoadmin backup "pre-update-NAME"
# Creates: economic-engine-pre-update-NAME.backup.sql
```

**SCP Backup (External Server):**
```bash
scp /path/to/backup.sql backupserver:/archive/
```

### Disaster Recovery

**If Database Corrupted:**

```bash
# 1. Stop server
service hytale-server stop

# 2. Restore from latest backup
mysql -u root -p hytale_economy < /backups/latest.sql

# 3. Start server
service hytale-server start
```

**If Server Crashes Mid-Calculation:**
```
Server restart automatically:
  - Loads last committed state from DB
  - Verifies integrity
  - Replays un-committed events from log
  - Continues normally

Result: Loss of at most 5 seconds of events
(All guild treasuries & commodities safe - ACID transactions)
```

**Total Data Loss (Catastrophic):**

Before resorting to this:
1. Check all backups
2. Try recovery tools
3. Consult support at support@economicengine.dev

If truly unrecoverable:
```bash
# Wipe and rebuild
rm /plugins/EconomicEngine/data.db
# Server restart auto-creates fresh economy
# All players start from scratch
# (Can redistribute starter funds if needed)

# Distribute compensation
/ecoadmin grant <player> 10000  # Award currency
/territory claim 0 0 <guild_id> # Reset key territories
```

## Security & Exploit Prevention

### Common Exploits & Prevention

**Exploit #1: Duplication (Creating items from nothing)**
```
Player: Sells wood to NPC for 100 gold
Then: Crashes server
Restart: Item reappears, money stays
Result: Free gold generation

Prevention: ✅ Automatic detection
  - System checksums all inventories at trade
  - Duplicate items flagged immediately
  - Trade rolled back
  - Player frozen pending investigation
```

**Exploit #2: Price Fixing (Coordinating prices with alts)**
```
XYZ_1: Buys all steel, keeps off market
XYZ_2: Sells own steel for 5x normal price
Result: Artificial inflation profits

Prevention: ✅ Anomaly detection
  - Market concentration >60% flagged
  - Wash trading patterns detected
  - Related IP addresses clustered
  - Orders cancelled, accounts investigated
```

**Exploit #3: Route Destruct Griefing**
```
Enemy guild: Interception convoy constantly
You guild: Can't export goods, territory dies
Result: Forced to surrender

Prevention: ⚠️ Limited, monitored
  - Document all interceptions
  - If >10 attacks same player, escalate
  - Call it economic warfare (allowed)
  - OR ban coordinated griefing (admin call)
```

### Admin Freeze Tools

```bash
/ecoadmin freeze <commodity_id>
  # Stops trading of commodity globally
  # Use for: Duplication suspicion, price spike

/ecoadmin suspend <guild_name>
  # Disables guild trading for 7 days
  # Use for: Multi-accounting, manipulation
  # Auto-unsuspend after duration

/ecoadmin ban-player <uuid>
  # Economic system only (can still play)
  # Cannot trade, cannot own guild territory
  # Use for: Repeated violations
```

## Communication with Players

### Announcing Economy Changes

**Before Major Update:**
```
SERVER ANNOUNCEMENT:
"Economy patch incoming [DATE]. Changes:
- Iron ore production increased 10%
- Farm tier costs reduced 20%
- Trade routes gain security bonus
Ready? Reset server at [TIME]"
```

**After Economic Shock:**
```
"[[SYSTEM]] Supply chain disruption detected!
Iron ore shortage causing 40% price spike.
Investment opportunity: New mines opening at Territory (20,5)."
```

**Addressing Complaints:**
- **"Gold too valuable"** → Supply glut ongoing, patience needed
- **"Prices too volatile"** → Wars affect markets, part of ecosystem
- **"Taxes too high"** → Vote with feet - move to lower-tax guild
- **"One guild dominates"** → Long-term self-correcting, monitor only

### Weekly Economy Report (Optional)

Send weekly summary to players:
```
━━━ WEEKLY ECONOMIC REPORT ━━━
Top Guild: Steel Cartel (treasury: $450K)
Price Movers: Iron +5%, Weapons -12%, Bread -2%
New Guilds: 3 this week
Territory Stability Avg: 61%
Active Wars: 2 (Eastern conflict, Supply war)
Biggest Opportunity: Wood shortage, +50% price

Next week: Watch for wheat harvest shortage ~Tuesday
```

---

For issues not covered here, contact: support@economicengine.dev
