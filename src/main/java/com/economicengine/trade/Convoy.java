package com.economicengine.trade;

import com.economicengine.economy.Commodity;

public class Convoy {
    public enum ConvoyStatus {
        FORMING, IN_TRANSIT, DELIVERED, INTERCEPTED, LOST, CANCELLED
    }

    private final int id;
    private final int originTerritoryId;
    private final int destinationTerritoryId;
    private final int guildId;
    private final int commodityId;
    private volatile double quantity;
    private volatile double cargoValue;
    private volatile int escortStrength; // Number of guards
    private volatile ConvoyStatus status;
    private final long createdAt;
    private volatile long departureTime;
    private volatile long arrivalTime;
    private volatile double currentLat; // For position tracking
    private volatile double currentLon;

    public Convoy(int id, int originTerritoryId, int destinationTerritoryId, 
                 int guildId, int commodityId, double quantity, double cargoValue) {
        this.id = id;
        this.originTerritoryId = originTerritoryId;
        this.destinationTerritoryId = destinationTerritoryId;
        this.guildId = guildId;
        this.commodityId = commodityId;
        this.quantity = quantity;
        this.cargoValue = cargoValue;
        this.status = ConvoyStatus.FORMING;
        this.escortStrength = 0;
        this.createdAt = System.currentTimeMillis();
    }

    public int getId() { return id; }
    public int getOriginTerritoryId() { return originTerritoryId; }
    public int getDestinationTerritoryId() { return destinationTerritoryId; }
    public int getGuildId() { return guildId; }
    public int getCommodityId() { return commodityId; }

    public double getQuantity() { return quantity; }
    public void setQuantity(double qty) { this.quantity = Math.max(0, qty); }

    public double getCargoValue() { return cargoValue; }
    public void setCargoValue(double value) { this.cargoValue = Math.max(0, value); }

    public int getEscortStrength() { return escortStrength; }
    public void setEscortStrength(int strength) { this.escortStrength = Math.max(0, strength); }

    public ConvoyStatus getStatus() { return status; }
    public void setStatus(ConvoyStatus status) { this.status = status; }

    public long getCreatedAt() { return createdAt; }
    public long getDepartureTime() { return departureTime; }
    public void setDepartureTime(long time) { this.departureTime = time; }

    public long getArrivalTime() { return arrivalTime; }
    public void setArrivalTime(long time) { this.arrivalTime = time; }

    public double getTransitTimeHours() {
        if (departureTime > 0 && arrivalTime > 0) {
            return (arrivalTime - departureTime) / 3600000.0;
        }
        return -1;
    }

    public double getRiskLevel() {
        // Higher escort strength reduces risk
        double baseRisk = 0.15;
        double escorts_mitigating = escortStrength > 0 ? 0.05 * escortStrength : 0;
        return Math.max(0.05, baseRisk - escorts_mitigating);
    }

    public void processInterception(double damagePercent) {
        double loss = quantity * damagePercent;
        quantity -= loss;
        cargoValue *= (1.0 - damagePercent);
    }

    @Override
    public String toString() {
        return String.format("Convoy #%d: %d units from territory %d to %d (value=%.2f, escorts=%d, status=%s)",
                id, (int)quantity, originTerritoryId, destinationTerritoryId, cargoValue, escortStrength, status);
    }
}
