package com.economicengine.territory;

import com.economicengine.database.DatabaseManager;
import com.economicengine.config.ConfigManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class TerritoryManager {
    private static final Logger logger = LoggerFactory.getLogger(TerritoryManager.class);
    private final DatabaseManager databaseManager;
    private final ConfigManager configManager;
    private final Map<String, Territory> territories = new ConcurrentHashMap<>();
    private final int gridSize;
    private volatile boolean loaded = false;

    public TerritoryManager(DatabaseManager databaseManager, ConfigManager configManager) {
        this.databaseManager = databaseManager;
        this.configManager = configManager;
        this.gridSize = configManager.getInt("territory.grid-size", 100);
        loadAllTerritories();
    }

    public synchronized void loadAllTerritories() {
        try (Connection conn = databaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM territories")) {

            while (rs.next()) {
                Territory territory = parseTerritory(rs);
                territories.put(territory.getCoordinates(), territory);
            }
            loaded = true;
            logger.info("Loaded " + territories.size() + " territories");
        } catch (SQLException e) {
            logger.error("Failed to load territories", e);
        }
    }

    private Territory parseTerritory(ResultSet rs) throws SQLException {
        Territory t = new Territory(
            rs.getInt("id"),
            rs.getInt("grid_x"),
            rs.getInt("grid_y")
        );
        t.setOwnerGuildId(rs.getInt("owner_guild_id"));
        t.setStability(rs.getDouble("stability"));
        t.setSecurity(rs.getDouble("security"));
        t.setInfrastructureTier(rs.getInt("infrastructure_tier"));
        t.setTaxRate(rs.getDouble("tax_rate"));
        t.setTradeConnectivity(rs.getDouble("trade_connectivity"));
        t.setCorruptionIndex(rs.getDouble("corruption_index"));
        t.setRebellionRisk(rs.getDouble("rebellion_risk"));
        t.setConflictState(Territory.ConflictState.valueOf(rs.getString("conflict_state")));
        return t;
    }

    public Territory getOrCreateTerritory(int gridX, int gridY) {
        String key = gridX + "," + gridY;
        Territory t = territories.get(key);
        if (t == null) {
            t = new Territory(territories.size() + 1, gridX, gridY);
            territories.put(key, t);
            persistTerritory(t);
            logger.info("Created new territory at " + key);
        }
        return t;
    }

    public Territory getTerritoryAt(int gridX, int gridY) {
        return territories.get(gridX + "," + gridY);
    }

    public void persistTerritory(Territory territory) {
        String sql = String.format(
            "INSERT OR REPLACE INTO territories " +
            "(id, grid_x, grid_y, owner_guild_id, stability, security, infrastructure_tier, " +
            "tax_rate, production_multiplier, trade_connectivity, corruption_index, rebellion_risk, " +
            "conflict_state, last_updated, created_at) VALUES " +
            "(%d, %d, %d, %d, %.2f, %.2f, %d, %.2f, %.2f, %.2f, %.2f, %.2f, '%s', %d, %d)",
            territory.getId(), territory.getGridX(), territory.getGridY(),
            territory.getOwnerGuildId(), territory.getStability(), territory.getSecurity(),
            territory.getInfrastructureTier(), territory.getTaxRate(),
            territory.getProductionMultiplier(), territory.getTradeConnectivity(),
            territory.getCorruptionIndex(), territory.getRebellionRisk(),
            territory.getConflictState().toString(), territory.getLastUpdated(), territory.getCreatedAt()
        );
        databaseManager.asyncInsert(sql);
    }

    public void claimTerritory(Territory territory, int guildId, double cost) throws Exception {
        if (territory.getOwnerGuildId() != 0 && territory.getOwnerGuildId() != guildId) {
            double requiredForce = 100 * configManager.getDouble("territory.capture-requirement-multiplier", 1.5);
            territory.setStability(Math.max(0, territory.getStability() - requiredForce));
        }

        territory.setOwnerGuildId(guildId);
        territory.setStability(Math.min(100, territory.getStability() + 25));
        persistTerritory(territory);
        logger.info("Guild " + guildId + " claimed territory at " + territory.getCoordinates());
    }

    public void degradeTerritory(Territory territory) {
        double degradationRate = configManager.getDouble("territory.degradation-rate-per-hour", 1.5);
        degradationRate = degradationRate / 3600.0; // Per second

        territory.addStability(-degradationRate);
        territory.setSecurity(Math.max(0, territory.getSecurity() - degradationRate * 0.5));
        territory.setCorruptionIndex(Math.min(1.0, territory.getCorruptionIndex() + degradationRate * 0.001));
        persistTerritory(territory);
    }

    public void recoverTerritory(Territory territory) {
        double recoveryRate = configManager.getDouble("territory.recovery-rate-per-hour", 2.0);
        recoveryRate = recoveryRate / 3600.0;

        territory.addStability(recoveryRate);
        territory.setSecurity(Math.min(100, territory.getSecurity() + recoveryRate * 0.7));
        territory.setCorruptionIndex(Math.max(0, territory.getCorruptionIndex() - recoveryRate * 0.0005));
        persistTerritory(territory);
    }

    public List<Territory> getTerritoriesOwnedBy(int guildId) {
        List<Territory> owned = new ArrayList<>();
        for (Territory t : territories.values()) {
            if (t.getOwnerGuildId() == guildId) {
                owned.add(t);
            }
        }
        return owned;
    }

    public List<Territory> getUnstableTerritories() {
        List<Territory> unstable = new ArrayList<>();
        for (Territory t : territories.values()) {
            if (t.isUnstable()) {
                unstable.add(t);
            }
        }
        return unstable;
    }

    public int getTerritoryCount() {
        return territories.size();
    }

    public Collection<Territory> getAllTerritories() {
        return new ArrayList<>(territories.values());
    }

    public int getGridSize() {
        return gridSize;
    }

    public boolean isLoaded() {
        return loaded;
    }
}
