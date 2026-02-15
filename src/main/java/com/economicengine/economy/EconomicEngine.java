package com.economicengine.economy;

import com.economicengine.database.DatabaseManager;
import com.economicengine.config.ConfigManager;
import com.economicengine.territory.TerritoryManager;
import com.economicengine.territory.Territory;
import com.economicengine.production.ProductionManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class EconomicEngine {
    private static final Logger logger = LoggerFactory.getLogger(EconomicEngine.class);
    private final DatabaseManager databaseManager;
    private final ConfigManager configManager;
    private final TerritoryManager territoryManager;
    private final ProductionManager productionManager;
    private final Map<Integer, Commodity> commodities = new ConcurrentHashMap<>();
    private final Map<String, WarState> warStates = new ConcurrentHashMap<>();
    private volatile double inflationRate = 0.0;
    private volatile boolean inRecession = false;

    public EconomicEngine(DatabaseManager databaseManager, ConfigManager configManager,
                         TerritoryManager territoryManager, ProductionManager productionManager) {
        this.databaseManager = databaseManager;
        this.configManager = configManager;
        this.territoryManager = territoryManager;
        this.productionManager = productionManager;
        initializeCommodities();
    }

    private void initializeCommodities() {
        addCommodity(new Commodity(1, "Iron Ore", 10.0));
        addCommodity(new Commodity(2, "Iron Ingot", 30.0));
        addCommodity(new Commodity(3, "Steel", 75.0));
        addCommodity(new Commodity(4, "Copper Ore", 12.0));
        addCommodity(new Commodity(5, "Copper Ingot", 35.0));
        addCommodity(new Commodity(6, "Gold Ore", 50.0));
        addCommodity(new Commodity(7, "Gold Ingot", 120.0));
        addCommodity(new Commodity(8, "Wheat", 5.0));
        addCommodity(new Commodity(9, "Flour", 15.0));
        addCommodity(new Commodity(10, "Bread", 25.0));
        addCommodity(new Commodity(11, "Wood", 8.0));
        addCommodity(new Commodity(12, "Lumber", 20.0));
        addCommodity(new Commodity(13, "Stone", 3.0));
        addCommodity(new Commodity(14, "Brick", 12.0));
        addCommodity(new Commodity(15, "Glass", 20.0));
        addCommodity(new Commodity(16, "Cloth", 18.0));
        addCommodity(new Commodity(17, "Leather", 22.0));
        addCommodity(new Commodity(18, "Weapons", 150.0));
        addCommodity(new Commodity(19, "Armor", 200.0));
        addCommodity(new Commodity(20, "Tool", 45.0));

        for (Commodity c : commodities.values()) {
            if (c.getName().contains("Ore") || c.getName().contains("raw")) {
                c.setStaple(true);
            }
        }

        logger.info("Initialized " + commodities.size() + " commodities");
    }

    public void addCommodity(Commodity commodity) {
        commodities.put(commodity.getId(), commodity);
        try (Connection conn = databaseManager.getConnection();
             Statement stmt = conn.createStatement()) {
            String sql = String.format(
                "INSERT OR IGNORE INTO commodities " +
                "(id, name, base_value, current_price, scarcity_index, volatility_index, global_supply, global_demand, last_updated) " +
                "VALUES (%d, '%s', %.2f, %.2f, %.2f, %.2f, %.2f, %.2f, %d)",
                commodity.getId(), commodity.getName(), commodity.getBaseValue(),
                commodity.getCurrentPrice(), commodity.getScarcityIndex(), commodity.getVolatilityIndex(),
                commodity.getGlobalSupply(), commodity.getGlobalDemand(), System.currentTimeMillis()
            );
            stmt.execute(sql);
            conn.commit();
        } catch (SQLException e) {
            logger.error("Failed to persist commodity", e);
        }
    }

    public Commodity getCommodity(int id) {
        return commodities.get(id);
    }

    public Commodity getCommodityByName(String name) {
        for (Commodity c : commodities.values()) {
            if (c.getName().equalsIgnoreCase(name)) {
                return c;
            }
        }
        return null;
    }

    public synchronized void recalculatePrices() {
        for (Commodity commodity : commodities.values()) {
            recalculatePriceForCommodity(commodity);
        }

        checkMarketConditions();

        if (configManager.getBoolean("economy.inflation-enabled", true)) {
            applyInflation();
        }

        logMarketState();
    }

    private void recalculatePriceForCommodity(Commodity commodity) {
        double supplyDemandRatio = commodity.getSupplyDemandRatio();
        double elasticity = configManager.getDouble("economy.demand-elasticity", 0.8);
        double baseVolatility = configManager.getDouble("economy.base-price-volatility", 0.15);
        
        // Price based on supply/demand (elastic)
        double demandFactor = Math.pow(supplyDemandRatio, -elasticity);
        
        // Scarcity increases volatility and price
        double scarcityFactor = commodity.getScarcityIndex();
        
        // Volatility from random market movements
        double volatilityFactor = commodity.getVolatilityIndex();
        double randomShock = 1.0 + (Math.random() - 0.5) * volatilityFactor * baseVolatility;
        
        // War demand multiplier
        String warKey = "global_war_state";
        double warMultiplier = warStates.containsKey(warKey) ? 1.5 : 1.0;
        
        double newPrice = commodity.getBaseValue() * demandFactor * scarcityFactor * 
                         randomShock * warMultiplier;
        
        // Prevent extreme prices
        double maxPrice = commodity.getBaseValue() * 5.0;
        double minPrice = commodity.getBaseValue() * 0.1;
        newPrice = Math.min(maxPrice, Math.max(minPrice, newPrice));
        
        commodity.setCurrentPrice(newPrice);
    }

    private void checkMarketConditions() {
        // Check for market concentration (monopoly)
        for (Commodity commodity : commodities.values()) {
            if (commodity.getGlobalSupply() > 0) {
                double supplyDemandRatio = commodity.getSupplyDemandRatio();
                
                if (supplyDemandRatio < 0.5) { // Supply shortage
                    commodity.setVolatilityIndex(commodity.getVolatilityIndex() * 1.2);
                    if (commodity.getScarcityIndex() < 3.0) {
                        commodity.setScarcityIndex(commodity.getScarcityIndex() + 0.1);
                    }
                } else if (supplyDemandRatio > 2.0) { // Supply glut
                    commodity.setVolatilityIndex(Math.max(0.05, commodity.getVolatilityIndex() * 0.8));
                    if (commodity.getScarcityIndex() > 0.5) {
                        commodity.setScarcityIndex(commodity.getScarcityIndex() - 0.1);
                    }
                }
            }
        }
    }

    private void applyInflation() {
        double inflationTarget = configManager.getDouble("economy.inflation-target-rate", 0.02);
        double totalValue = commodities.values().stream()
            .mapToDouble(c -> c.getCurrentPrice() * c.getGlobalSupply())
            .sum();
        double totalProduction = productionManager.getTotalMonthlyProduction();
        
        if (totalProduction > totalValue * 1.1) {
            inflationRate = Math.min(0.05, inflationRate + 0.001);
            for (Commodity c : commodities.values()) {
                c.setCurrentPrice(c.getCurrentPrice() * (1.0 + inflationRate));
            }
        }
    }

    public void simulateWarDemand(String warRegionKey, double demandMultiplier) {
        warStates.put(warRegionKey, new WarState(demandMultiplier));
        
        Commodity weapons = getCommodityByName("Weapons");
        Commodity armor = getCommodityByName("Armor");
        Commodity steel = getCommodityByName("Steel");
        
        if (weapons != null) weapons.addDemand(weapons.getGlobalDemand() * demandMultiplier);
        if (armor != null) armor.addDemand(armor.getGlobalDemand() * demandMultiplier);
        if (steel != null) steel.addDemand(steel.getGlobalDemand() * demandMultiplier);
        
        logger.info("War demand activated in " + warRegionKey);
    }

    public void endWarDemand(String warRegionKey) {
        warStates.remove(warRegionKey);
        logger.info("War demand ended in " + warRegionKey);
    }

    public void simulateSupplyShock(int commodityId, double supply) {
        Commodity commodity = commodities.get(commodityId);
        if (commodity != null) {
            double oldSupply = commodity.getGlobalSupply();
            double shockMultiplier = configManager.getDouble("economy.supply-shock-multiplier", 2.0);
            
            if (supply < oldSupply * 0.2) { // Significant reduction
                commodity.setVolatilityIndex(commodity.getVolatilityIndex() * shockMultiplier);
                commodity.setScarcityIndex(Math.min(3.0, commodity.getScarcityIndex() * 1.5));
            }
            
            commodity.setGlobalSupply(supply);
            logger.info("Supply shock for " + commodity.getName() + ": " + oldSupply + " -> " + supply);
        }
    }

    private void logMarketState() {
        List<Commodity> volatile_commodities = commodities.values().stream()
            .filter(c -> c.getVolatilityIndex() > 0.5)
            .sorted((a, b) -> Double.compare(b.getVolatilityIndex(), a.getVolatilityIndex()))
            .limit(5)
            .toList();

        if (!volatile_commodities.isEmpty()) {
            logger.debug("Volatile commodities: " + volatile_commodities);
        }
    }

    public Collection<Commodity> getAllCommodities() {
        return new ArrayList<>(commodities.values());
    }

    public double getGlobalWealth() {
        return commodities.values().stream()
            .mapToDouble(c -> c.getCurrentPrice() * c.getGlobalSupply())
            .sum();
    }

    public boolean isInRecession() {
        return inRecession;
    }

    public void checkRecessio() {
        double recessionProbability = configManager.getDouble("economy.recession-probability-per-day", 0.05);
        if (Math.random() < recessionProbability) {
            inRecession = true;
            for (Commodity c : commodities.values()) {
                c.setGlobalDemand(c.getGlobalDemand() * 0.85);
            }
            logger.warn("RECESSION STARTED");
        } else if (inRecession && Math.random() < 0.1) {
            inRecession = false;
            for (Commodity c : commodities.values()) {
                c.setGlobalDemand(c.getGlobalDemand() * 1.05);
            }
            logger.info("Recession ended");
        }
    }

    public static class WarState {
        public final double demandMultiplier;
        public final long startTime;

        public WarState(double demandMultiplier) {
            this.demandMultiplier = demandMultiplier;
            this.startTime = System.currentTimeMillis();
        }
    }
}
