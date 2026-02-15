package com.economicengine.territory;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class Territory {
    public enum ConflictState {
        PEACE, SKIRMISH, WAR, SIEGE
    }

    private final int id;
    private final int gridX;
    private final int gridY;
    private int ownerGuildId;
    private volatile double stability;
    private volatile double security;
    private volatile int infrastructureTier;
    private volatile double taxRate;
    private volatile double productionMultiplier;
    private volatile double tradeConnectivity;
    private volatile double corruptionIndex;
    private volatile double rebellionRisk;
    private volatile ConflictState conflictState;
    private volatile long lastUpdated;
    private final long createdAt;
    private final Map<Integer, Double> commodityProduction;

    public Territory(int id, int gridX, int gridY) {
        this.id = id;
        this.gridX = gridX;
        this.gridY = gridY;
        this.stability = 100.0;
        this.security = 50.0;
        this.infrastructureTier = 1;
        this.taxRate = 0.10;
        this.productionMultiplier = 1.0;
        this.tradeConnectivity = 0.5;
        this.corruptionIndex = 0.0;
        this.rebellionRisk = 0.0;
        this.conflictState = ConflictState.PEACE;
        this.createdAt = System.currentTimeMillis();
        this.lastUpdated = this.createdAt;
        this.commodityProduction = new ConcurrentHashMap<>();
    }

    public int getId() { return id; }
    public int getGridX() { return gridX; }
    public int getGridY() { return gridY; }
    public int getOwnerGuildId() { return ownerGuildId; }
    public void setOwnerGuildId(int guildId) { this.ownerGuildId = guildId; }

    public double getStability() { return stability; }
    public void setStability(double stability) {
        this.stability = Math.min(100.0, Math.max(0.0, stability));
        this.lastUpdated = System.currentTimeMillis();
    }

    public void addStability(double amount) {
        setStability(stability + amount);
    }

    public double getSecurity() { return security; }
    public void setSecurity(double security) {
        this.security = Math.min(100.0, Math.max(0.0, security));
        this.lastUpdated = System.currentTimeMillis();
    }

    public int getInfrastructureTier() { return infrastructureTier; }
    public void setInfrastructureTier(int tier) {
        this.infrastructureTier = Math.min(10, Math.max(1, tier));
        this.productionMultiplier = 1.0 + (tier - 1) * 0.15;
        this.lastUpdated = System.currentTimeMillis();
    }

    public void upgradeInfrastructure() {
        if (infrastructureTier < 10) {
            setInfrastructureTier(infrastructureTier + 1);
        }
    }

    public double getTaxRate() { return taxRate; }
    public void setTaxRate(double rate) {
        this.taxRate = Math.min(0.5, Math.max(0.0, rate));
        this.lastUpdated = System.currentTimeMillis();
    }

    public double getProductionMultiplier() { return productionMultiplier; }

    public double getTradeConnectivity() { return tradeConnectivity; }
    public void setTradeConnectivity(double connectivity) {
        this.tradeConnectivity = Math.min(1.0, Math.max(0.0, connectivity));
        this.lastUpdated = System.currentTimeMillis();
    }

    public double getCorruptionIndex() { return corruptionIndex; }
    public void setCorruptionIndex(double corruption) {
        this.corruptionIndex = Math.min(1.0, Math.max(0.0, corruption));
        this.lastUpdated = System.currentTimeMillis();
    }

    public double getRebellionRisk() { return rebellionRisk; }
    public void setRebellionRisk(double risk) {
        this.rebellionRisk = Math.min(1.0, Math.max(0.0, risk));
        this.lastUpdated = System.currentTimeMillis();
    }

    public ConflictState getConflictState() { return conflictState; }
    public void setConflictState(ConflictState state) {
        this.conflictState = state;
        this.lastUpdated = System.currentTimeMillis();
    }

    public long getLastUpdated() { return lastUpdated; }
    public long getCreatedAt() { return createdAt; }

    public void setCommodityProduction(int commodityId, double rate) {
        commodityProduction.put(commodityId, rate);
    }

    public double getCommodityProduction(int commodityId) {
        return commodityProduction.getOrDefault(commodityId, 0.0);
    }

    public Map<Integer, Double> getAllCommodityProduction() {
        return new HashMap<>(commodityProduction);
    }

    public boolean isRebelling() {
        return rebellionRisk > 0.5;
    }

    public boolean isUnstable() {
        return stability < 50.0;
    }

    public boolean isHighStability() {
        return stability >= 75.0;
    }

    public double getProductivityMultiplier() {
        double baseMultiplier = productionMultiplier;
        if (stability < 50.0) {
            baseMultiplier *= (0.75 - (50.0 - stability) * 0.01);
        }
        if (security >= 70.0) {
            baseMultiplier *= 1.2;
        }
        if (corruptionIndex > 0.5) {
            baseMultiplier *= (1.0 - corruptionIndex * 0.3);
        }
        return baseMultiplier;
    }

    public int distanceTo(Territory other) {
        return Math.max(Math.abs(this.gridX - other.gridX), 
                       Math.abs(this.gridY - other.gridY));
    }

    public String getCoordinates() {
        return gridX + "," + gridY;
    }

    @Override
    public String toString() {
        return String.format("Territory[%d] at (%d,%d) owned by guild %d, stability=%.1f, security=%.1f",
                id, gridX, gridY, ownerGuildId, stability, security);
    }
}
