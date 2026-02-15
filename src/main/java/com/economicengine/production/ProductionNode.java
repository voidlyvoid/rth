package com.economicengine.production;

public class ProductionNode {
    private final String id;
    private final int territoryId;
    private final String nodeType; // FARM, MINE, FACTORY, etc.
    private final int commodityId;
    private final double baseProductionRate;
    private volatile double currentEfficiency;
    private volatile int activeWorkers;
    private volatile long lastProductionTick;
    private volatile double lastProductionAmount;

    public ProductionNode(String id, int territoryId, String nodeType, int commodityId, double baseRate) {
        this.id = id;
        this.territoryId = territoryId;
        this.nodeType = nodeType;
        this.commodityId = commodityId;
        this.baseProductionRate = baseRate;
        this.currentEfficiency = 1.0;
        this.activeWorkers = 0;
        this.lastProductionTick = System.currentTimeMillis();
        this.lastProductionAmount = 0;
    }

    public String getId() { return id; }
    public int getTerritoryId() { return territoryId; }
    public String getNodeType() { return nodeType; }
    public int getCommodityId() { return commodityId; }
    public double getBaseProductionRate() { return baseProductionRate; }
    
    public double getCurrentEfficiency() { return currentEfficiency; }
    public void setCurrentEfficiency(double efficiency) {
        this.currentEfficiency = Math.min(1.0, Math.max(0.0, efficiency));
    }

    public int getActiveWorkers() { return activeWorkers; }
    public void setActiveWorkers(int workers) { this.activeWorkers = Math.max(0, workers); }

    public long getLastProductionTick() { return lastProductionTick; }
    public double getLastProductionAmount() { return lastProductionAmount; }
    public void setLastProductionAmount(double amount) { this.lastProductionAmount = amount; }

    @Override
    public String toString() {
        return String.format("%s node at territory %d (eff=%.1f%%, workers=%d)",
                nodeType, territoryId, currentEfficiency * 100, activeWorkers);
    }
}
