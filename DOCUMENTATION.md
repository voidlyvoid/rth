# 📚 Economic Engine - Documentation Index

**Hytale Persistent Economic Civilization Engine v1.0.0**

Complete documentation for deployment, usage, configuration, and troubleshooting.

---

## 🎯 Start Here

### First Time Users
**Read in this order:**
1. **[QUICKSTART.md](QUICKSTART.md)** ⚡ (5 minutes) - Get running immediately
2. **[DEPLOYMENT.md](DEPLOYMENT.md)** 🎮 (20 minutes) - Full usage guide & commands

### Admins & Operators
**Read in this order:**
1. **[DEPLOYMENT.md](DEPLOYMENT.md#troubleshooting--debugging)** - Admin guide & debugging
2. **[TROUBLESHOOTING.md](TROUBLESHOOTING.md)** 🐛 - Problem solving
3. **[docs/CONFIG_REFERENCE.md](docs/CONFIG_REFERENCE.md)** - Configuration tuning

### Developers & Architects
**Read in this order:**
1. **[docs/TECHNICAL_WHITEPAPER.md](docs/TECHNICAL_WHITEPAPER.md)** - Complete architecture
2. **[docs/ADMIN_MANUAL.md](docs/ADMIN_MANUAL.md)** - Advanced operations
3. **[docs/ECONOMICS_GUIDE.md](docs/ECONOMICS_GUIDE.md)** - Game theory & mechanics

---

## 📖 Documentation Files

### Quick References
| File | Purpose | Read Time |
|------|---------|-----------|
| [QUICKSTART.md](QUICKSTART.md) | 5-minute setup guide | 5 min |
| [DEPLOYMENT.md](DEPLOYMENT.md) | Full installation & usage | 20 min |
| [TROUBLESHOOTING.md](TROUBLESHOOTING.md) | Problem diagnosis & fixes | 15 min |
| [BUILD.md](BUILD.md) | Build from source | 5 min |

### Comprehensive Documentation
| File | Purpose | Read Time |
|------|---------|-----------|
| [docs/TECHNICAL_WHITEPAPER.md](docs/TECHNICAL_WHITEPAPER.md) | 40-page architecture guide | 60 min |
| [docs/CONFIG_REFERENCE.md](docs/CONFIG_REFERENCE.md) | All 50+ parameters explained | 30 min |
| [docs/ADMIN_MANUAL.md](docs/ADMIN_MANUAL.md) | Admin procedures & crisis management | 45 min |
| [docs/ECONOMICS_GUIDE.md](docs/ECONOMICS_GUIDE.md) | Economic theory & player strategies | 40 min |

---

## 🚀 Getting Started

### 1. Deploy the Plugin (5 min)

```powershell
# Copy JAR to server
Copy-Item economic-engine-1.0.0.jar "C:\path\to\hytale\plugins\"

# Start server
./hytale-server.exe

# Verify in-game
/economy status
```

See **[QUICKSTART.md](QUICKSTART.md)** for detailed steps.

### 2. Understand the System (20 min)

Read **[DEPLOYMENT.md](DEPLOYMENT.md)** to understand:
- All player commands (`/economy`, `/guild`, `/trade`, etc.)
- How the economy works
- Configuration basics
- Troubleshooting common issues

### 3. Configure for Your Server (10 min)

Edit `plugins/EconomicEngine/config.yml`:
- Territory grid size
- Commodity count
- Production rates
- etc.

Reconfigure anytime with: `/ecoadmin reload`

See **[docs/CONFIG_REFERENCE.md](docs/CONFIG_REFERENCE.md)** for all options.

### 4. Monitor & Maintain (Ongoing)

Daily:
```
/economy status           # Check health
/ecoadmin report anomalies    # Check for fraud
```

Weekly:
```
/dashboard economy        # Economic overview
```

See **[TROUBLESHOOTING.md](TROUBLESHOOTING.md)** for diagnostics.

---

## 🎮 For Players

### Commands Quick Reference

**Economy:**
```
/economy status              # Market overview
/economy commodities         # All item prices
/economy market <item>       # Item price history
/economy holdings           # Your inventory
```

**Territory:**
```
/territory claim <x> <y>    # Claim land
/territory info <x> <y>     # Territory details
/territory status           # Your territories
```

**Guild:**
```
/guild create <name>        # Create guild
/guild invite <player>      # Add member
/guild treasury             # Gold balance
/guild members              # Member list
/guild rankings             # Top guilds
```

**Trade:**
```
/trade create <from> <to> <item> <qty>  # Create route
/trade list                 # Your convoys
/trade info <id>            # Convoy details
```

**Dashboard:**
```
/dashboard economy          # Economic metrics
/dashboard territory        # Territory map
/dashboard supply           # Supply/demand
/dashboard guilds           # Guild stats
```

Full reference: **[DEPLOYMENT.md](DEPLOYMENT.md#-usage-guide)**

---

## 🔧 For Administrators

### Daily Tasks

```
# Every startup:
/ecoadmin status            # Verify all systems

# Hourly monitoring:
/ecoadmin report performance    # Check speed

# Daily checks:
/ecoadmin report anomalies      # Fraud detection
/dashboard economy              # Economic health

# Weekly maintenance:
/ecoadmin report database       # Database integrity
```

### Common Issues

| Issue | Solution | Reference |
|-------|----------|-----------|
| Plugin won't load | Check JAR, verify Java 11+, review logs | [TROUBLESHOOTING.md](TROUBLESHOOTING.md#issue-plugin-wont-load) |
| Database locked | Remove lock file, restart | [TROUBLESHOOTING.md](TROUBLESHOOTING.md#issue-database-locked) |
| Running slowly | Reduce calculations, increase memory | [TROUBLESHOOTING.md](TROUBLESHOOTING.md#issue-running-slowly) |
| Economy not working | Check plugin status, reload | [TROUBLESHOOTING.md](TROUBLESHOOTING.md#issue-economy-not-working) |
| Prices stuck | Reset cache with `/ecoadmin reload` | [TROUBLESHOOTING.md](TROUBLESHOOTING.md#issue-price-stucknot-updating) |

Full troubleshooting: **[TROUBLESHOOTING.md](TROUBLESHOOTING.md)**

### Advanced Administration

#### Backup & Recovery
See: **[DEPLOYMENT.md](DEPLOYMENT.md#backup--recovery)**

#### MySQL Setup
See: **[DEPLOYMENT.md](DEPLOYMENT.md#mysql-setup-for-500-players)**

#### Performance Tuning
See: **[DEPLOYMENT.md](DEPLOYMENT.md#performance-tuning)**

#### Emergency Procedures
See: **[TROUBLESHOOTING.md](TROUBLESHOOTING.md#emergency-procedures)**

---

## 🏗️ For Architects & Developers

### System Architecture

**Core Components:**
- Territory System (grid-based ownership)
- Economy Engine (supply-demand pricing)
- Guild System (player organizations)
- Production System (multi-stage supply chains)
- Trade System (convoy logistics)
- Stability Engine (territory health)
- Event System (batched async processing)
- Anti-Exploit System (fraud detection)

**Full Architecture:** **[docs/TECHNICAL_WHITEPAPER.md](docs/TECHNICAL_WHITEPAPER.md)**

### Database Schema

**10+ Tables:**
- territories (grid locations)
- commodities (pricing & history)
- guilds (player organizations)
- convoys (trade routes)
- production_nodes (mining, farming, crafting)
- transactions (complete audit log)
- and more...

**Schema Reference:** **[docs/TECHNICAL_WHITEPAPER.md](docs/TECHNICAL_WHITEPAPER.md#database-schema)**

### Economic Formulas

**Price Calculation:**
```
Price = BasePrice 
  × (Demand/Supply)^Elasticity
  × ScarcityIndex
  × VolatilityShock
  × WarDemandMultiplier
```

**Stability Calculation:**
```
Stability = 100
  - ActivityImpact × 0.15
  - PvPImpact × variable
  + InfraBonus × 0.25 × 0.5
  + TradeBonus × 0.25 × 0.4
  + SecurityBonus × 0.20 × 0.5
```

**Complete Formulas:** **[docs/ECONOMICS_GUIDE.md](docs/ECONOMICS_GUIDE.md)** & **[docs/TECHNICAL_WHITEPAPER.md](docs/TECHNICAL_WHITEPAPER.md)**

### Performance Specifications

| Operation | Time | Throughput |
|-----------|------|-----------|
| Price calculation | 15ms | 1000+ commodities/s |
| Stability recalc | 35ms | 100x100 territories |
| Event batch | 50ms | <5000 events/batch |
| Database write | <5ms | Async queue |

**Performance Benchmarks:** **[docs/TECHNICAL_WHITEPAPER.md](docs/TECHNICAL_WHITEPAPER.md#performance-benchmarks)**

---

## 🎓 Learning Path

### Beginner (New to plugin)
1. [QUICKSTART.md](QUICKSTART.md) - Get it running
2. [DEPLOYMENT.md](DEPLOYMENT.md) - Understand features
3. Try commands in-game

**Time:** 1 hour

### Intermediate (Operating live server)
1. [DEPLOYMENT.md](DEPLOYMENT.md) - Full reference
2. [TROUBLESHOOTING.md](TROUBLESHOOTING.md) - Problem solving
3. [docs/CONFIG_REFERENCE.md](docs/CONFIG_REFERENCE.md) - Tuning
4. Daily monitoring with `/ecoadmin report`

**Time:** 5 hours

### Advanced (Optimizing & extending)
1. [docs/TECHNICAL_WHITEPAPER.md](docs/TECHNICAL_WHITEPAPER.md) - Architecture
2. [docs/ADMIN_MANUAL.md](docs/ADMIN_MANUAL.md) - Advanced ops
3. [docs/ECONOMICS_GUIDE.md](docs/ECONOMICS_GUIDE.md) - Game theory
4. Custom configuration & tuning
5. Performance monitoring & optimization

**Time:** 20+ hours

---

## 📊 Feature Overview

### What's Included

✅ **Territory System** - Grid-based land ownership  
✅ **Guild System** - Player organizations with treasuries  
✅ **Economy Engine** - Supply-demand based pricing  
✅ **Production** - Multi-stage supply chains  
✅ **Trade** - Convoy logistics with risk  
✅ **Stability** - Territory success metrics  
✅ **Events** - Batched async processing  
✅ **Anti-Exploit** - Fraud detection  
✅ **Admin Dashboard** - Real-time monitoring  
✅ **6 Command Sets** - Player & admin interfaces  

**Full Feature List:** [DEPLOYMENT.md](DEPLOYMENT.md) or [docs/TECHNICAL_WHITEPAPER.md](docs/TECHNICAL_WHITEPAPER.md)

### What's NOT Included

- Cross-server economy (single server only)
- Web dashboard (text-based admin commands)
- Seasons/weather system (can be added)
- PvP combat integration (can be customized)
- Marketplace NPCs (not implemented)

---

## 🆘 Getting Help

### Troubleshooting Workflow

1. **Check [TROUBLESHOOTING.md](TROUBLESHOOTING.md)**
   - Look for your specific issue
   - Follow diagnostic steps
   - Try suggested fixes

2. **If not found, run diagnostics:**
   ```
   /ecoadmin report full
   /ecoadmin report performance
   /ecoadmin report database
   ```

3. **Check logs:**
   ```powershell
   Get-Content "hytale-server.log" | Select-String "economic" -Context 3
   ```

4. **Review relevant docs:**
   - System errors → [docs/TECHNICAL_WHITEPAPER.md](docs/TECHNICAL_WHITEPAPER.md)
   - Configuration → [docs/CONFIG_REFERENCE.md](docs/CONFIG_REFERENCE.md)
   - Procedures → [docs/ADMIN_MANUAL.md](docs/ADMIN_MANUAL.md)

### Support Resources

- **Quick answers:** [TROUBLESHOOTING.md](TROUBLESHOOTING.md)
- **How-to guides:** [DEPLOYMENT.md](DEPLOYMENT.md)
- **Technical details:** [docs/TECHNICAL_WHITEPAPER.md](docs/TECHNICAL_WHITEPAPER.md)
- **Configuration:** [docs/CONFIG_REFERENCE.md](docs/CONFIG_REFERENCE.md)

---

## 📋 Quick Reference

### Most Common Commands

```
# Admin
/ecoadmin status                 # System health
/ecoadmin reload                 # Reload config
/ecoadmin report <type>         # Generate report
/ecoadmin freeze <territory>    # Pause production

# Player Economy
/economy status                 # Market overview
/guild create <name>           # Create guild
/territory claim <x> <y>       # Claim land
/trade create <from> <to> <item> <qty>  # Start trade
```

### Configuration Files

- **Main:** `plugins/EconomicEngine/config.yml`
- **Database:** `plugins/EconomicEngine/data.db` (SQLite)
- **Backups:** `plugins/EconomicEngine/backups/`
- **Logs:** `hytale-server.log`

### File Structure

```
HytaleEconomicEngine/
├── QUICKSTART.md                  ← Start here!
├── DEPLOYMENT.md                  ← Full guide
├── TROUBLESHOOTING.md             ← Problem solving
├── BUILD.md                       ← Build instructions
├── economic-engine-1.0.0.jar      ← Your plugin
└── docs/
    ├── TECHNICAL_WHITEPAPER.md    ← Architecture
    ├── CONFIG_REFERENCE.md        ← All settings
    ├── ADMIN_MANUAL.md            ← Admin guide
    └── ECONOMICS_GUIDE.md         ← Game theory
```

---

## ✅ Deployment Checklist

- [ ] JAR copied to `plugins/`
- [ ] Server started without errors
- [ ] `/economy status` returns success
- [ ] Database file created
- [ ] Configuration file created
- [ ] Player commands working
- [ ] Admin commands working
- [ ] Backups being created

---

## 📫 Documentation Summary

| Document | Purpose | Audience |
|----------|---------|----------|
| [QUICKSTART.md](QUICKSTART.md) | 5-minute setup | Everyone |
| [DEPLOYMENT.md](DEPLOYMENT.md) | Full usage & troubleshooting | Players & Admins |
| [TROUBLESHOOTING.md](TROUBLESHOOTING.md) | Problem diagnosis | Admins |
| [BUILD.md](BUILD.md) | Building from source | Developers |
| [docs/TECHNICAL_WHITEPAPER.md](docs/TECHNICAL_WHITEPAPER.md) | Complete architecture | Architects |
| [docs/CONFIG_REFERENCE.md](docs/CONFIG_REFERENCE.md) | All configuration | Admins |
| [docs/ADMIN_MANUAL.md](docs/ADMIN_MANUAL.md) | Advanced operations | Admins |
| [docs/ECONOMICS_GUIDE.md](docs/ECONOMICS_GUIDE.md) | Economic theory | Designers |

---

## 🎉 You're Ready!

**To get started:**
1. Read [QUICKSTART.md](QUICKSTART.md) (5 minutes)
2. Deploy JAR to plugins directory
3. Start server
4. Enjoy your persistent economic world!

**Questions?** Check [TROUBLESHOOTING.md](TROUBLESHOOTING.md)

---

**Version 1.0.0 - Release Date: February 14, 2026**

Complete, production-ready economic simulation for Hytale.
