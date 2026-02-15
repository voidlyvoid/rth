package com.economicengine.events;

public class EconomicEvent {
    public enum EventType {
        RESOURCE_MINED, TRADE_COMPLETED, PLAYER_KILLED, TERRITORY_ATTACKED,
        STRUCTURE_DESTROYED, MARKET_ORDER_FILLED, INFRASTRUCTURE_UPGRADED,
        GUILD_CREATED, PRODUCTION_COMPLETED, EMBARGO_INITIATED
    }

    private final EventType eventType;
    private final int guildId;
    private final int territoryId;
    private final int commodityId;
    private final double amount;
    private final String description;
    private final long timestamp;

    public EconomicEvent(EventType eventType, int guildId, int territoryId, 
                        int commodityId, double amount, String description) {
        this.eventType = eventType;
        this.guildId = guildId;
        this.territoryId = territoryId;
        this.commodityId = commodityId;
        this.amount = amount;
        this.description = description;
        this.timestamp = System.currentTimeMillis();
    }

    public EventType getEventType() { return eventType; }
    public int getGuildId() { return guildId; }
    public int getTerritoryId() { return territoryId; }
    public int getCommodityId() { return commodityId; }
    public double getAmount() { return amount; }
    public String getDescription() { return description; }
    public long getTimestamp() { return timestamp; }

    @Override
    public String toString() {
        return String.format("EconomicEvent[%s] guild=%d, territory=%d, amount=%.2f",
                eventType, guildId, territoryId, amount);
    }
}
