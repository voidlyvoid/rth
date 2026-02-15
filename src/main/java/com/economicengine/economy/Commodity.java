package com.economicengine.economy;

import java.util.*;

public class Commodity {
    private final int id;
    private final String name;
    private final double baseValue;
    private volatile double currentPrice;
    private volatile double scarcityIndex;
    private volatile double volatilityIndex;
    private volatile double globalSupply;
    private volatile double globalDemand;
    private final LinkedList<Double> priceHistory;
    private volatile long lastUpdated;
    private volatile boolean isStaple;

    public Commodity(int id, String name, double baseValue) {
        this.id = id;
        this.name = name;
        this.baseValue = baseValue;
        this.currentPrice = baseValue;
        this.scarcityIndex = 1.0;
        this.volatilityIndex = 0.15;
        this.globalSupply = 1000.0;
        this.globalDemand = 900.0;
        this.priceHistory = new LinkedList<>();
        this.lastUpdated = System.currentTimeMillis();
        this.isStaple = false;
        priceHistory.add(baseValue);
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public double getBaseValue() { return baseValue; }

    public double getCurrentPrice() { return currentPrice; }
    public void setCurrentPrice(double price) {
        if (price > 0) {
            this.currentPrice = price;
            this.lastUpdated = System.currentTimeMillis();
            synchronized (priceHistory) {
                priceHistory.addLast(price);
                if (priceHistory.size() > 1440) { // Keep 24 hours of minute data
                    priceHistory.removeFirst();
                }
            }
        }
    }

    public double getScarcityIndex() { return scarcityIndex; }
    public void setScarcityIndex(double index) {
        this.scarcityIndex = Math.max(0.1, Math.min(3.0, index));
    }

    public double getVolatilityIndex() { return volatilityIndex; }
    public void setVolatilityIndex(double volatility) {
        this.volatilityIndex = Math.max(0.05, Math.min(2.0, volatility));
    }

    public double getGlobalSupply() { return globalSupply; }
    public void setGlobalSupply(double supply) {
        this.globalSupply = Math.max(0, supply);
    }

    public void addSupply(double amount) {
        setGlobalSupply(globalSupply + amount);
    }

    public void removeSupply(double amount) {
        setGlobalSupply(Math.max(0, globalSupply - amount));
    }

    public double getGlobalDemand() { return globalDemand; }
    public void setGlobalDemand(double demand) {
        this.globalDemand = Math.max(0, demand);
    }

    public void addDemand(double amount) {
        setGlobalDemand(globalDemand + amount);
    }

    public double getSupplyDemandRatio() {
        return globalDemand > 0 ? globalSupply / globalDemand : 1.0;
    }

    public List<Double> getPriceHistory(int limit) {
        synchronized (priceHistory) {
            int start = Math.max(0, priceHistory.size() - limit);
            return new ArrayList<>(priceHistory.subList(start, priceHistory.size()));
        }
    }

    public double getAveragePriceLastHour() {
        List<Double> hourly = getPriceHistory(60);
        return hourly.stream().mapToDouble(Double::doubleValue).average().orElse(currentPrice);
    }

    public double getPriceTrendPercent() {
        List<Double> hourly = getPriceHistory(60);
        if (hourly.size() < 2) return 0;
        double oldPrice = hourly.get(0);
        double newPrice = hourly.get(hourly.size() - 1);
        return ((newPrice - oldPrice) / oldPrice) * 100.0;
    }

    public long getLastUpdated() { return lastUpdated; }

    public boolean isStaple() { return isStaple; }
    public void setStaple(boolean staple) { this.isStaple = staple; }

    @Override
    public String toString() {
        return String.format("%s (ID %d): %.2f (%.1f%% trend, scarcity=%.2f)",
                name, id, currentPrice, getPriceTrendPercent(), scarcityIndex);
    }
}
