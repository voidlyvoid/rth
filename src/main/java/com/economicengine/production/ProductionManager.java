package com.economicengine.production;

import com.economicengine.database.DatabaseManager;
import com.economicengine.config.ConfigManager;
import com.economicengine.territory.TerritoryManager;
import com.economicengine.territory.Territory;
import com.economicengine.economy.Commodity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class ProductionManager {
    private static final Logger logger = LoggerFactory.getLogger(ProductionManager.class);
    private final DatabaseManager databaseManager;
    private final ConfigManager configManager;
    private final TerritoryManager territoryManager;
    private final Map<String, ProductionNode> productionNodes = new ConcurrentHashMap<>();
    private final Map<Integer, Double> supplyChainMultipliers = new ConcurrentHashMap<>();
    private volatile double totalMonthlyProduction = 0;

    public ProductionManager(DatabaseManager databaseManager, ConfigManager configManager,
                           TerritoryManager territoryManager) {
        this.databaseManager = databaseManager;
        this.configManager = configManager;
        this.territoryManager = territoryManager;
        initializeSupplyChains();
    }

    private void initializeSupplyChains() {
        // Iron chain: Ore -> Ingot -> Steel (3 stages)
        supplyChainMultipliers.put(1, 1.0);    // Iron Ore base
        supplyChainMultipliers.put(2, 0.8);    // Iron Ingot (80% conversion efficiency)
        supplyChainMultipliers.put(3, 0.6);    // Steel (60% cumulative efficiency)

        // Copper chain
        supplyChainMultipliers.put(4, 1.0);    // Copper Ore
        supplyChainMultipliers.put(5, 0.8);    // Copper Ingot

        // Gold chain
        supplyChainMultipliers.put(6, 1.0);    // Gold Ore
        supplyChainMultipliers.put(7, 0.8);    // Gold Ingot

        // Agricultural chain
        supplyChainMultipliers.put(8, 1.0);    // Wheat
        supplyChainMultipliers.put(9, 0.85);   // Flour
        supplyChainMultipliers.put(10, 0.7);   // Bread

        // Wood chain
        supplyChainMultipliers.put(11, 1.0);   // Wood
        supplyChainMultipliers.put(12, 0.9);   // Lumber

        // Stone/construction chain
        supplyChainMultipliers.put(13, 1.0);   // Stone
        supplyChainMultipliers.put(14, 0.8);   // Brick
        supplyChainMultipliers.put(15, 0.7);   // Glass

        // Armor production chain
        supplyChainMultipliers.put(16, 1.0);   // Cloth
        supplyChainMultipliers.put(17, 1.0);   // Leather
        supplyChainMultipliers.put(18, 0.5);   // Weapons (complex multi-input)
        supplyChainMultipliers.put(19, 0.4);   // Armor (complex)
        supplyChainMultipliers.put(20, 0.6);   // Tool
    }

    public void createProductionNode(Territory territory, String nodeType, int commodityId, double baseRate) {
        String key = territory.getId() + ":" + nodeType;
        ProductionNode node = new ProductionNode(key, territory.getId(), nodeType, commodityId, baseRate);
        productionNodes.put(key, node);
        logger.info("Created " + nodeType + " node in territory " + territory.getId());
    }

    public synchronized void processProduction() {
        totalMonthlyProduction = 0;
        int activeNodes = 0;

        for (ProductionNode node : productionNodes.values()) {
            Territory territory = territoryManager.getTerritoryAt(
                findTerritoryCoordinates(node.getTerritoryId())
            );
            
            if (territory == null) continue;

            double production = calculateNodeProduction(node, territory);
            if (production > 0) {
                activeNodes++;
                totalMonthlyProduction += production;
                node.setLastProductionAmount(production);
                persistProduction(node, production);
            }
        }

        logger.debug("Processed production: " + activeNodes + " active nodes, " + 
                    String.format("%.2f", totalMonthlyProduction) + " total output");
    }

    private double calculateNodeProduction(ProductionNode node, Territory territory) {
        // Base production
        double baseRate = node.getBaseProductionRate();
        
        // Territory stability modifier
        double stabilityModifier = 1.0;
        if (territory.getStability() < 50.0) {
            stabilityModifier = configManager.getDouble("production.stability-production-penalty", 0.10);
            stabilityModifier = 1.0 - stabilityModifier * ((50.0 - territory.getStability()) / 50.0);
        }

        // Infrastructure bonus
        double infrastructureBonus = 1.0;
        double bonusPerTier = configManager.getDouble("production.infrastructure-bonus-per-tier", 0.15);
        infrastructureBonus = 1.0 + (territory.getInfrastructureTier() - 1) * bonusPerTier;

        // Security bonus (only if security >= threshold)
        double securityBonus = 1.0;
        int securityThreshold = configManager.getInt("production.security-bonus-threshold", 70);
        if (territory.getSecurity() >= securityThreshold) {
            double boost = configManager.getDouble("production.security-production-boost", 0.20);
            securityBonus = 1.0 + boost;
        }

        // Workforce participation
        double minParticipation = configManager.getDouble("production.workforce-participation-min", 0.3);
        double maxParticipation = configManager.getDouble("production.workforce-participation-max", 0.8);
        double workforceParticipation = minParticipation + 
            (maxParticipation - minParticipation) * (territory.getStability() / 100.0);

        // Supply chain efficiency (upstream availability)
        double supplyChainBonus = getSupplyChainEfficiency(node.getCommodityId());

        // Efficiency degradation over time
        double nodeEfficiency = node.getCurrentEfficiency();

        // Final production
        double production = baseRate * stabilityModifier * infrastructureBonus * securityBonus * 
                          workforceParticipation * supplyChainBonus * nodeEfficiency;

        // Degrade node efficiency over time (maintenance required)
        node.setCurrentEfficiency(Math.max(0.3, nodeEfficiency - 0.001));

        return production;
    }

    private double getSupplyChainEfficiency(int commodityId) {
        // Check if inputs are available
        Double multiplier = supplyChainMultipliers.get(commodityId);
        if (multiplier == null) return 1.0;

        // Complex: map commodity to its inputs
        // For now, return the base multiplier
        return multiplier;
    }

    private void persistProduction(ProductionNode node, double amount) {
        String sql = String.format(
            "INSERT INTO production_nodes (territory_id, node_type, commodity_id, base_production_rate, current_efficiency, last_production_tick) " +
            "VALUES (%d, '%s', %d, %.2f, %.2f, %d) " +
            "ON CONFLICT(territory_id, node_type) DO UPDATE SET current_efficiency = excluded.current_efficiency, last_production_tick = excluded.last_production_tick",
            node.getTerritoryId(), node.getNodeType(), node.getCommodityId(),
            node.getBaseProductionRate(), node.getCurrentEfficiency(), System.currentTimeMillis()
        );
        databaseManager.asyncInsert(sql);
    }

    private int[] findTerritoryCoordinates(int territoryId) {
        for (Territory t : territoryManager.getAllTerritories()) {
            if (t.getId() == territoryId) {
                return new int[]{t.getGridX(), t.getGridY()};
            }
        }
        return null;
    }

    public double getTotalMonthlyProduction() {
        return totalMonthlyProduction;
    }

    public Collection<ProductionNode> getAllProductionNodes() {
        return new ArrayList<>(productionNodes.values());
    }

    public int getProductionNodeCount() {
        return productionNodes.size();
    }
}
