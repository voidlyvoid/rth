# Configuration Reference

Complete guide to all configuration options in `config.yml`.

## Database Configuration

### SQLite (Default)

```yaml
database:
  type: sqlite
  sqlite-path: plugins/EconomicEngine/data.db
  connection-pool-size: 10
```

- **type:** "sqlite" (default) or "mysql"
- **sqlite-path:** File location (creates if not exists)
- **connection-pool-size:** Max concurrent connections (default: 10, recommend 20 for 500 players)

### MySQL

```yaml
database:
  type: mysql
  mysql-host: localhost
  mysql-port: 3306
  mysql-database: hytale_economy
  mysql-user: root
  mysql-password: ""
  connection-pool-size: 20
```

For production MySQL:
- Ensure database exists
- User has CREATE/INSERT/UPDATE/DELETE permissions
- Connection timeout set to 30s
- Recommend MySQL 5.7+ or 8.0+

## Territory Configuration

```yaml
territory:
  # Map dimensions
  grid-size: 100                      # Grid width/height (100x100 = 10,000 territories)
  grid-type: square                   # square or hex (hex not yet implemented)
  
  # Stability mechanics
  stability-check-interval-ticks: 1200  # Recalculate every 60 seconds
  degradation-rate-per-hour: 1.5        # Stability loss per hour (no activity)
  recovery-rate-per-hour: 2.0           # Stability gain per hour (active)
  rebellion-threshold: 20               # Stability < this triggers rebellion risk
  
  # Territory control
  capture-requirement-multiplier: 1.5   # Damage multiplier to capture territory
```

### Territory Economics

- **stability-check-interval-ticks:** Lower = more responsive, higher = cheaper
  - Default 1200 = once per minute
  - Minimum 100 (tick-safe)
  - Maximum 2400 (2min)

- **degradation-rate-per-hour:** How fast stability drops
  - 1.0 = 1% per hour
  - 1.5 = 1.5% per hour (default, medium)
  - 3.0 = 3% per hour (fast)

- **recovery-rate-per-hour:** How fast stability recovers
  - Should be > degradation for equilibrium
  - Default 2.0 (33% faster than degradation = +1 stability net per hour)

- **rebellion-threshold:** Below this, rebellion is possible
  - 20 = very unstable before rebellion possible
  - 50 = moderate instability required
  - 75 = high bar for rebellion

## Economy Configuration

```yaml
economy:
  # Market dynamics
  base-price-volatility: 0.15           # Base volatility (15% range)
  supply-shock-multiplier: 2.0          # Volatility multiplier during supply shock
  demand-elasticity: 0.8                # Price sensitivity to supply changes
  
  # Market analysis
  price-history-retention-days: 30      # Days of history to keep
  market-concentration-threshold: 0.60  # Single supplier % before flag
  
  # Macroeconomics
  inflation-enabled: true               # Enable inflation simulation
  inflation-target-rate: 0.02           # Target 2% annual inflation
  recession-probability-per-day: 0.05   # 5% chance per day
```

### Price Volatility Examples

With base-price-volatility: 0.15

```
Iron Ore at 10 copper:
  Random shock: 10 ± (0.5 * 0.15 * 0.15) = 10 ± 0.01
  Range: 9.99 to 10.01 (0.1%)

During war (volatilityIndex = 2.0):
  Random shock: 10 ± (0.5 * 2.0 * 0.15) = 10 ± 0.15
  Range: 9.85 to 10.15 (1.5%)
```

Adjust `base-price-volatility`:
- 0.05 = very stable markets (less interesting)
- 0.15 = realistic (default)
- 0.30 = volatile (dramatic price swings)
- 0.50 = chaotic (hard to plan economically)

### Demand Elasticity

- Low (0.4): Price barely moves (inelastic - essentials)
- Medium (0.8): Realistic response (default)
- High (1.2): Big price changes (luxury goods)

```
Price = Base * (Demand/Supply)^Elasticity

Supply = Demand: Price = Base
Supply = half demand:
  Elasticity 0.4: Price = Base * 1.32 (+32%)
  Elasticity 0.8: Price = Base * 1.74 (+74%)
  Elasticity 1.2: Price = Base * 2.30 (+130%)
```

For immersive economy, recommend:
- Ore: 0.6 (inelastic - always need)
- Weapons: 1.2 (elastic - reduce use if expensive)
- Luxury: 1.5 (super elastic - avoid if pricey)

## Production Configuration

```yaml
production:
  # Base production
  base-production-rate: 100.0           # Units per production cycle
  
  # Infrastructure
  infrastructure-bonus-per-tier: 0.15   # +15% per tier (1.0x at tier 1, 2.35x at tier 10)
  
  # Security
  security-bonus-threshold: 70          # Bonus if security >= this %
  security-production-boost: 0.20       # +20% production bonus
  
  # Stability effects
  stability-malus-threshold: 50         # Below this, production suffers
  stability-production-penalty: 0.10    # -10% per 5 stability below threshold
  
  # Workforce
  workforce-participation-min: 0.3      # 30% minimum (even low stability)
  workforce-participation-max: 0.8      # 80% maximum (even perfect)
```

### Production Formula Breakdown

```
Production = BaseRate 
  * StabilityMultiplier 
  * InfrastructureBonus 
  * SecurityBonus (if security >= 70)
  * WorkforceParticipation 
  * UpstreamAvailability 
  * NodeEfficiency
```

### Example Configuration Profiles

**Hardcore (High difficulty):**
```yaml
production:
  base-production-rate: 50.0           # Slower production
  security-bonus-threshold: 80         # Hard to get bonus
  stability-malus-threshold: 60        # More penalties
  workforce-participation-max: 0.6     # Harder to get workers
```

**Casual (Fast progression):**
```yaml
production:
  base-production-rate: 200.0          # Fast production
  security-bonus-threshold: 50         # Easy bonus
  stability-malus-threshold: 30        # Few penalties
  workforce-participation-max: 0.95    # Easy workers
```

## Trade Configuration

```yaml
trade:
  # Transportation
  base-transport-cost-per-block: 0.01   # Currency per block per unit
  
  # Safety
  bandit-encounter-base-probability: 0.05  # 5% interception base
  security-level-reduction-per-point: 0.02 # -2% interception per security point
  
  # Losses
  partial-loss-ratio-on-attack: 0.6    # 60% lost to bandits on interception
  convoy-interception-damage-max: 0.8  # Max 80% destroyed
```

### Transport Cost Calculation Examples

**Iron Ingots from Territory A to B:**
- Distance: 4 blocks
- Quantity: 100 units
- Transport cost = 4 * 100 * 0.01 = 40 currency
- Commodity price: 30 currency
- **Transport = 13% of commodity value**

Adjust base-transport-cost-per-block:
- 0.001 = extremely cheap (5-10 min for continental trade)
- 0.01 = realistic (creates interesting cost dynamics)
- 0.05 = very expensive (forces local economies to specialize)

### Interception Safety

```
InterceptionProb = 5% - (SecurityReduction) - (EscortMitigation)

Safe ally territory (90% security):
  5% - 9% = -4% (floor: 0.5%)

Enemy territory (10% security):
  5% - 1% = 4%
  With 5 guards: 4% - 0.25% = 3.75%
```

## Guild Configuration

```yaml
guild:
  # Membership
  max-members-free: 50                 # Basic guild size
  max-members-premium: 500             # Upgraded (future feature)
  
  # Taxation
  tax-rate-min: 0.0                    # Minimum guild tax (0%)
  tax-rate-max: 0.50                   # Maximum guild tax (50%)
  
  # Treasury
  treasury-daily-maintenance-percent: 0.001  # 0.1% daily cost (3% monthly)
  
  # Claiming
  territory-claim-cost: 10000.0         # Currency to claim territory
```

### Tax Rate Guidance

- 0% = gives all production away (rebellion likely)
- 5% = light taxation (stability+)
- 10-15% = ideal (FairMax bonus)
- 20% = heavy (stability-)
- 30%+ = extreme (stability--)
- 50% = servility (rebellion likely)

Config recommends max 0.50 for balance.

## Stability Configuration

```yaml
stability:
  # Bonuses/penalties
  high-stability-bonus: 1.25            # Tier 1: 25% bonus to production
  medium-stability-bonus: 1.0           # Tier 2: baseline
  low-stability-penalty: 0.75           # Tier 3: 25% penalty
  
  # Calculation weights
  infrastructure-quality-weight: 0.25
  trade-flow-weight: 0.25
  security-weight: 0.20
  tax-fairness-weight: 0.15
  player-activity-weight: 0.15
```

Weights must sum to ~1.0. Recommended balance:

```
infrastructure: 0.25 = upgrades matter
trade: 0.25 = commerce critical
security: 0.20 = military important
tax: 0.15 = governance matters
activity: 0.15 = player count important
```

For hardcore economies, increase infrastructure to 0.35 (make upgrades essential).

## Infrastructure Upgrade Configuration

```yaml
infrastructure:
  security:
    cost-per-tier: 5000.0              # $5K per tier
    max-tier: 10
    security-per-tier: 10              # +10 security per tier
  
  industrial:
    cost-per-tier: 8000.0              # $8K per tier
    max-tier: 10
    production-bonus-per-tier: 0.15    # +15% per tier
```

### Upgrade Cost Scenarios

**Tier 1 -> 10 industrial:**
- Cost = 8 tiers * $8K = $64K treasury
- Benefit = 2.35x production (1 + 9*0.15)
- Payback = (2.35-1) * 100 units/day = 135 extra units/day
- ROI at 30 currency/unit = 4,050 currency/day profit
- Payback time = 16 days

Adjust costs to make infrastructure feel impactful:
- High costs (15K+) = major commitment
- Low costs (2K) = easy to max
- Default (8K) = 2-3 weeks investment

## Logging Configuration

```yaml
logging:
  level: INFO                           # DEBUG, INFO, WARN, ERROR
  log-all-trades: true                  # Log every trade
  log-all-production: true              # Log every production cycle
  log-territory-changes: true           # Log territory updates
```

Set to DEBUG only for troubleshooting (verbose output).

## Hot Reloading

After editing config.yml, run:
```bash
/ecoadmin reload
```

All values reload except:
- Server port
- Database type
- Grid size (requires restart)

---

## Best Practices

### For Casual Servers

```yaml
production:
  base-production-rate: 150.0
  workforce-participation-max: 0.9
territory:
  degradation-rate-per-hour: 0.5
  recovery-rate-per-hour: 1.0
economy:
  base-price-volatility: 0.10
```

Result: Fast progression, stable prices, new players catch up quickly.

### For Competitive Servers

```yaml
production:
  base-production-rate: 80.0
  stability-malus-threshold: 60
economy:
  base-price-volatility: 0.25
trade:
  base-transport-cost-per-block: 0.05
```

Result: High stakes, strategic depth, economic warfare matters.

### For RP/Roleplay Servers

```yaml
production:
  base-production-rate: 100.0
territory:
  stability-check-interval-ticks: 1800  # 90 second recalc
economy:
  inflation-enabled: true
trade:
  bandit-encounter-base-probability: 0.2
```

Result: Dramatic price changes, danger on routes, historical narrative.

---

See ECONOMICS_GUIDE.md for game balance recommendations.
