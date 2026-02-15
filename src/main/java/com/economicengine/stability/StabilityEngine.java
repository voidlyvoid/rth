package com.economicengine.stability;

import com.economicengine.database.DatabaseManager;
import com.economicengine.config.ConfigManager;
import com.economicengine.territory.TerritoryManager;
import com.economicengine.territory.Territory;
import com.economicengine.production.ProductionManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class StabilityEngine {
    private static final Logger logger = LoggerFactory.getLogger(StabilityEngine.class);
    private final DatabaseManager databaseManager;
    private final ConfigManager configManager;
    private final TerritoryManager territoryManager;
    private final ProductionManager productionManager;
    private final Map<Integer, Integer> pvpDeathCount = new ConcurrentHashMap<>();
    private final Map<Integer, Double> tradeFlowVolume = new ConcurrentHashMap<>();
    private int rebellionThreshold;

    public StabilityEngine(DatabaseManager databaseManager, ConfigManager configManager,
                         TerritoryManager territoryManager, ProductionManager productionManager) {
        this.databaseManager = databaseManager;
        this.configManager = configManager;
        this.territoryManager = territoryManager;
        this.productionManager = productionManager;
        this.rebellionThreshold = configManager.getInt("territory.rebellion-threshold", 20);
    }

    public synchronized void recalculateAllStability() {
        for (Territory territory : territoryManager.getAllTerritories()) {
            recalculateTerritoryStability(territory);
        }
        logger.debug("Recalculated stability for all territories");
    }

    public synchronized void recalculateTerritoryStability(Territory territory) {
        double newStability = 100.0;

        // Player activity density factor (0-100)
        double playerActivityFactor = calculatePlayerActivityFactor(territory);
        double playerActivityWeight = configManager.getDouble("stability.player-activity-weight", 0.15);
        newStability -= (100.0 - playerActivityFactor) * playerActivityWeight;

        // PvP death impact (0-100)
        double pvpFactor = calculatePvPImpact(territory);
        newStability -= pvpFactor;

        // Infrastructure quality factor (0-100)
        double infrastructureFactor = calculateInfrastructureQuality(territory);
        double infrastructureWeight = configManager.getDouble("stability.infrastructure-quality-weight", 0.25);
        newStability += infrastructureFactor * infrastructureWeight * 0.5;

        // Trade flow factor
        double tradeFlowFactor = calculateTradeFlow(territory);
        double tradeFlowWeight = configManager.getDouble("stability.trade-flow-weight", 0.25);
        newStability += tradeFlowFactor * tradeFlowWeight * 0.4;

        // Tax fairness impact
        double taxFairnessFactor = calculateTaxFairness(territory);
        double taxFairnessWeight = configManager.getDouble("stability.tax-fairness-weight", 0.15);
        newStability += taxFairnessFactor * taxFairnessWeight * 0.4;

        // Security level impact
        double securityWeight = configManager.getDouble("stability.security-weight", 0.20);
        newStability += (territory.getSecurity() / 100.0) * securityWeight * 0.5;

        // Clamp to valid range
        newStability = Math.min(100.0, Math.max(0.0, newStability));

        // Check for rebellion
        boolean wasRebelling = territory.isRebelling();
        if (newStability < rebellionThreshold) {
            territory.setRebellionRisk(1.0 - (newStability / rebellionThreshold));
        } else {
            territory.setRebellionRisk(Math.max(0, territory.getRebellionRisk() - 0.05));
        }

        if (newStability < rebellionThreshold && !wasRebelling) {
            logger.warn("REBELLION ALERT: Territory " + territory.getId() + " at risk!");
        }

        territory.setStability(newStability);
        territoryManager.persistTerritory(territory);
    }

    private double calculatePlayerActivityFactor(Territory territory) {
        // This would integrate with actual player activity tracking
        // For now, estimate based on territory stability
        return Math.min(100, Math.max(10, territory.getStability()));
    }

    private double calculatePvPImpact(Territory territory) {
        Integer deaths = pvpDeathCount.getOrDefault(territory.getId(), 0);
        double impact = Math.min(50.0, deaths * 0.5); // Each death reduces stability by 0.5
        if (deaths > 0) {
            pvpDeathCount.put(territory.getId(), Math.max(0, deaths - 1)); // Decay over time
        }
        return impact;
    }

    private double calculateInfrastructureQuality(Territory territory) {
        int tier = territory.getInfrastructureTier();
        return (tier / 10.0) * 100.0; // 10-100 scale
    }

    private double calculateTradeFlow(Territory territory) {
        Double flow = tradeFlowVolume.getOrDefault(territory.getId(), 0.0);
        // Normalize flow to 0-100 scale
        // Higher trade means better stability
        return Math.min(100.0, flow / 100.0);
    }

    private double calculateTaxFairness(Territory territory) {
        // Tax fairness: ideally tax is 10-20%, penalties for extremes
        double taxRate = territory.getTaxRate();
        double fairRange = 0.20; // Acceptable range 0.10-0.30
        double fairCenter = 0.15;
        double deviation = Math.abs(taxRate - fairCenter);
        
        if (deviation <= fairRange) {
            return 100.0 * (1.0 - deviation / fairRange);
        } else {
            return Math.max(0, 50.0 * (1.0 - deviation / 0.50));
        }
    }

    public void recordPvPDeath(Territory territory) {
        int count = pvpDeathCount.getOrDefault(territory.getId(), 0);
        pvpDeathCount.put(territory.getId(), count + 1);
        logger.debug("PvP death recorded in territory " + territory.getId());
    }

    public void recordTradeFlow(Territory territory, double value) {
        Double current = tradeFlowVolume.getOrDefault(territory.getId(), 0.0);
        tradeFlowVolume.put(territory.getId(), current + value);
    }

    public double getTerritoryStability(Territory territory) {
        return territory.getStability();
    }

    public List<Territory> getHighStabilityTerritories() {
        return territoryManager.getAllTerritories().stream()
            .filter(Territory::isHighStability)
            .toList();
    }

    public List<Territory> getLowStabilityTerritories() {
        return territoryManager.getUnstableTerritories();
    }
}
