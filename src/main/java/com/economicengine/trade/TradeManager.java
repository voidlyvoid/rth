package com.economicengine.trade;

import com.economicengine.database.DatabaseManager;
import com.economicengine.config.ConfigManager;
import com.economicengine.economy.EconomicEngine;
import com.economicengine.economy.Commodity;
import com.economicengine.territory.TerritoryManager;
import com.economicengine.territory.Territory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class TradeManager {
    private static final Logger logger = LoggerFactory.getLogger(TradeManager.class);
    private final DatabaseManager databaseManager;
    private final ConfigManager configManager;
    private final EconomicEngine economicEngine;
    private final TerritoryManager territoryManager;
    private final Map<Integer, Convoy> convoys = new ConcurrentHashMap<>();
    private volatile int nextConvoyId = 1;

    public TradeManager(DatabaseManager databaseManager, ConfigManager configManager,
                       EconomicEngine economicEngine, TerritoryManager territoryManager) {
        this.databaseManager = databaseManager;
        this.configManager = configManager;
        this.economicEngine = economicEngine;
        this.territoryManager = territoryManager;
    }

    public Convoy createConvoy(int originTerritoryId, int destinationTerritoryId, 
                              int guildId, int commodityId, double quantity, double cargoValue) {
        Convoy convoy = new Convoy(nextConvoyId++, originTerritoryId, destinationTerritoryId, 
                                  guildId, commodityId, quantity, cargoValue);
        
        double transportCost = calculateTransportCost(originTerritoryId, destinationTerritoryId, quantity);
        convoy.setCargoValue(cargoValue - transportCost);
        
        convoys.put(convoy.getId(), convoy);
        persistConvoy(convoy);
        
        logger.info("Convoy created: " + convoy);
        return convoy;
    }

    public void departConvoy(Convoy convoy) {
        convoy.setDepartureTime(System.currentTimeMillis());
        convoy.setStatus(Convoy.ConvoyStatus.IN_TRANSIT);
        persistConvoy(convoy);
    }

    public void completeConvoy(Convoy convoy) {
        convoy.setArrivalTime(System.currentTimeMillis());
        convoy.setStatus(Convoy.ConvoyStatus.DELIVERED);
        persistConvoy(convoy);
        
        logger.info("Convoy delivered: " + convoy);
    }

    public void interceptConvoy(Convoy convoy) {
        double interceptionDamage = configManager.getDouble("trade.convoy-interception-damage-max", 0.8);
        
        // Escort strength reduces damage
        double damageReduction = convoy.getEscortStrength() * 0.05;
        double actualDamage = Math.max(0.2, interceptionDamage - damageReduction);
        
        convoy.processInterception(actualDamage);
        convoy.setStatus(Convoy.ConvoyStatus.INTERCEPTED);
        persistConvoy(convoy);
        
        logger.warn("Convoy intercepted: " + convoy);
    }

    public synchronized void processConvoyMovement() {
        for (Convoy convoy : convoys.values()) {
            if (convoy.getStatus() != Convoy.ConvoyStatus.IN_TRANSIT) { continue; }
            
            // Calculate interception probability
            double baseProb = configManager.getDouble("trade.bandit-encounter-base-probability", 0.05);
            Territory destTerritory = findTerritory(convoy.getDestinationTerritoryId());
            
            if (destTerritory != null) {
                double territorySecurityReduction = destTerritory.getSecurity() / 100.0 * 0.1;
                double interceptionProb = baseProb - territorySecurityReduction;
                
                if (Math.random() < interceptionProb) {
                    interceptConvoy(convoy);
                } else if (System.currentTimeMillis() - convoy.getDepartureTime() > 120000) { // 2 minute transit
                    completeConvoy(convoy);
                }
            }
        }
    }

    private double calculateTransportCost(int originId, int destinationId, double quantity) {
        Territory origin = findTerritory(originId);
        Territory destination = findTerritory(destinationId);
        
        if (origin == null || destination == null) {
            return 0;
        }

        int distance = origin.distanceTo(destination);
        double costPerUnit = configManager.getDouble("trade.base-transport-cost-per-block", 0.01);
        
        // Security affects toll rates
        double tollMultiplier = destination.getTaxRate() * quantity * 100;
        
        return distance * quantity * costPerUnit + tollMultiplier;
    }

    public double calculateArbitrage(int commodityId, Territory originTerritory, Territory destTerritory) {
        Commodity commodity = economicEngine.getCommodity(commodityId);
        if (commodity == null) return 0;

        // Price difference between territories (modeled on region multiplier)
        double basePriceVariance = 0.15;
        double originPrice = commodity.getCurrentPrice() * (1.0 + (Math.random() - 0.5) * basePriceVariance);
        double destPrice = commodity.getCurrentPrice() * (1.0 + (Math.random() - 0.5) * basePriceVariance);
        
        return destPrice - originPrice;
    }

    public void recordTrade(int sellerGuildId, int buyerGuildId, int commodityId, 
                           double quantity, double unitPrice) {
        double totalValue = quantity * unitPrice;
        String sql = String.format(
            "INSERT INTO trades (seller_guild_id, buyer_guild_id, commodity_id, quantity, unit_price, total_value, completed_at, status) " +
            "VALUES (%d, %d, %d, %.2f, %.2f, %.2f, %d, 'COMPLETED')",
            sellerGuildId, buyerGuildId, commodityId, quantity, unitPrice, totalValue, System.currentTimeMillis()
        );
        databaseManager.asyncInsert(sql);
    }

    private void persistConvoy(Convoy convoy) {
        String sql = String.format(
            "INSERT OR REPLACE INTO convoys " +
            "(id, origin_territory_id, destination_territory_id, guild_id, commodity_id, quantity, cargo_value, escort_strength, status, created_at) " +
            "VALUES (%d, %d, %d, %d, %d, %.2f, %.2f, %d, '%s', %d)",
            convoy.getId(), convoy.getOriginTerritoryId(), convoy.getDestinationTerritoryId(),
            convoy.getGuildId(), convoy.getCommodityId(), convoy.getQuantity(), convoy.getCargoValue(),
            convoy.getEscortStrength(), convoy.getStatus().toString(), convoy.getCreatedAt()
        );
        databaseManager.asyncInsert(sql);
    }

    private Territory findTerritory(int territoryId) {
        for (Territory t : territoryManager.getAllTerritories()) {
            if (t.getId() == territoryId) {
                return t;
            }
        }
        return null;
    }

    public Collection<Convoy> getAllConvoys() {
        return new ArrayList<>(convoys.values());
    }

    public Convoy getConvoy(int convoyId) {
        return convoys.get(convoyId);
    }

    public int getConvoyCount() {
        return convoys.size();
    }
}
