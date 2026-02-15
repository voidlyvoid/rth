# 🚀 Quick Start - First Time Setup (5 Minutes)

Get the Economic Engine running in 5 minutes or less.

---

## Step 1: Copy One File (1 minute)

```powershell
# Copy the JAR file to your server
Copy-Item economic-engine-1.0.0.jar "C:\path\to\hytale\plugins\"

# Verify it's there
Get-Item "C:\path\to\hytale\plugins\economic-engine-1.0.0.jar"
# Size should be ~19 MB
```

**That's it!** The plugin is deployed.

---

## Step 2: Start Server (1 minute)

```powershell
# Start your Hytale server normally
cd C:\path\to\hytale
./hytale-server.exe

# Watch the console for these messages:
# [INFO] Economic Engine loading...
# [INFO] Database initialized
# [INFO] Configuration loaded
# [INFO] All systems ready
```

**Database & config auto-created!** ✅

---

## Step 3: Verify Installation (1 minute)

```
In-game, run this command:
/economy status

You should see:
✓ Economy System v1.0.0
✓ Loaded 0 territories
✓ 20 commodities active
✓ Connected to: SQLite

If you see this, you're done! 🎉
```

---

## Step 4: First Commands (2 minutes)

Try these in-game:

```
# See current prices
/economy commodities

# See market specifics
/economy market iron

# Create a guild (requires 3 players)
/guild create MyGuild

# Claim a territory (with guild)
/territory claim 50 50

# Check your territory
/territory info 50 50
```

**That's everything you need to start!**

---

## 📁 What Was Created

After startup, check your server directory:

```
plugins/
├── economic-engine-1.0.0.jar ← You copied this
└── EconomicEngine/
    ├── config.yml ← Settings (can edit while playing)
    ├── data.db ← Database (SQLite, automatic)
    └── backups/
        └── data-DATETIME.db ← Auto-hourly backups
```

---

## What's Running Now?

✅ **Territory System** - Claim land, build infrastructure  
✅ **Economy** - 20 commodities, dynamic prices  
✅ **Production** - Mining, farming, crafting chains  
✅ **Trade** - Move goods between territories  
✅ **Guilds** - Corporate organizations  
✅ **Price Market** - Supply/demand based pricing  
✅ **Stability** - Territory success metrics  
✅ **Anti-Fraud** - Prevents exploits  

**Everything is working!**

---

## Next: Read the Docs

- 🎮 **Players:** See player commands in [DEPLOYMENT.md](DEPLOYMENT.md#-usage-guide)
- 🔧 **Admins:** See admin tools in [DEPLOYMENT.md](DEPLOYMENT.md#-troubleshooting--debugging)
- ⚙️ **Config:** Adjust settings in [CONFIG_REFERENCE.md](docs/CONFIG_REFERENCE.md)
- 🏗️ **Architecture:** Technical details in [TECHNICAL_WHITEPAPER.md](docs/TECHNICAL_WHITEPAPER.md)
- 🐛 **Issues:** Troubleshooting in [TROUBLESHOOTING.md](TROUBLESHOOTING.md)

---

## Common First Questions

### "How do players make money?"

Players earn gold by:
1. Mining resources at production nodes
2. Trading goods between territories
3. Completing guild quests
4. Taxing their guild members (as leader)

### "How do prices work?"

Prices are automatic! They change based on:
- How much players are supplying
- How much players are demanding
- Random market shocks (volatility)
- Wars (demand spikes for weapons)

**No admin input needed – it's all player-driven!**

### "What if something breaks?"

Run: `/ecoadmin reload`

If that doesn't work, see [TROUBLESHOOTING.md](TROUBLESHOOTING.md)

### "Can I customize settings?"

Yes! Edit `plugins/EconomicEngine/config.yml` while server is running.

Then run: `/ecoadmin reload`

### "Do I need MySQL?"

**Not for 200-500 players.** SQLite (included) works great.

Only use MySQL if you have 500+ players or need replication.

---

## Performance Expectations

| Players | Memory | Latency | Storage |
|---------|--------|---------|---------|
| 50 | 1GB | <100ms | 100MB |
| 200 | 2GB | <200ms | 500MB |
| 500 | 4GB | <200ms | 2GB |

**Your setup:** Check memory with `/ecoadmin report`

---

## Daily Operations

### Every Day:
```
✓ Check: /economy status
✓ Monitor: /dashboard economy
```

### Every Week:
```
✓ Verify backups exist: plugins/EconomicEngine/backups/
✓ Check fraud: /ecoadmin report anomalies
```

### Every Month:
```
✓ Review: /dashboard guilds (top earners)
✓ Analyze: /ecoadmin report full (system health)
```

---

## That's Everything for Day 1! 🎉

Your economic simulation is **live and working**.

Players can now:
- Claim territories
- Mine resources
- Trade goods
- Form guilds
- Build infrastructure
- Compete economically

**Enjoy your persistent economic world!**

---

**Next:** Read [DEPLOYMENT.md](DEPLOYMENT.md) for full command reference and advanced setup.

**Having issues?** Check [TROUBLESHOOTING.md](TROUBLESHOOTING.md)
