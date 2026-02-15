package com.economicengine.events;

import com.economicengine.database.DatabaseManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.locks.ReentrantLock;

public class EventBatchProcessor {
    private static final Logger logger = LoggerFactory.getLogger(EventBatchProcessor.class);
    private final DatabaseManager databaseManager;
    private final Queue<EconomicEvent> eventQueue = new ConcurrentLinkedQueue<>();
    private final ReentrantLock batchLock = new ReentrantLock();
    private volatile long lastBatchTime = System.currentTimeMillis();
    private volatile int eventCount = 0;

    public EventBatchProcessor(DatabaseManager databaseManager) {
        this.databaseManager = databaseManager;
    }

    public void queueEvent(EconomicEvent event) {
        eventQueue.offer(event);
        eventCount++;
    }

    public synchronized void processBatch() {
        if (eventQueue.isEmpty()) {
            return;
        }

        batchLock.lock();
        try {
            List<EconomicEvent> batch = new ArrayList<>();
            EconomicEvent event;
            while ((event = eventQueue.poll()) != null && batch.size() < 100) {
                batch.add(event);
            }

            for (EconomicEvent ev : batch) {
                processEvent(ev);
            }

            logger.debug("Processed batch of " + batch.size() + " events (total processed: " + eventCount + ")");
        } finally {
            batchLock.unlock();
        }
    }

    private void processEvent(EconomicEvent event) {
        switch (event.getEventType()) {
            case RESOURCE_MINED:
                handleResourceMined(event);
                break;
            case TRADE_COMPLETED:
                handleTradeCompleted(event);
                break;
            case PLAYER_KILLED:
                handlePlayerKilled(event);
                break;
            case TERRITORY_ATTACKED:
                handleTerritoryAttacked(event);
                break;
            case STRUCTURE_DESTROYED:
                handleStructureDestroyed(event);
                break;
            case MARKET_ORDER_FILLED:
                handleMarketOrderFilled(event);
                break;
            default:
                logger.warn("Unknown event type: " + event.getEventType());
        }
        persistEventLog(event);
    }

    private void handleResourceMined(EconomicEvent event) {
        // Commodity supply increases
        // Territory stability may increase (economic activity)
    }

    private void handleTradeCompleted(EconomicEvent event) {
        // Trade volume recorded
        // Commodity demand/supply adjusted
        // Guild treasuries updated
    }

    private void handlePlayerKilled(EconomicEvent event) {
        // Territory stability may decrease
        // PvP death count increases
    }

    private void handleTerritoryAttacked(EconomicEvent event) {
        // Territory security may decrease
        // Conflict state updated
    }

    private void handleStructureDestroyed(EconomicEvent event) {
        // Infrastructure degradation
        // Territory stability impact
    }

    private void handleMarketOrderFilled(EconomicEvent event) {
        // Market order matching
        // Price impact calculation
    }

    private void persistEventLog(EconomicEvent event) {
        String sql = String.format(
            "INSERT INTO transaction_log (timestamp, event_type, guild_id, territory_id, amount, description) " +
            "VALUES (%d, '%s', %d, %d, %.2f, '%s')",
            System.currentTimeMillis(), event.getEventType(), event.getGuildId(),
            event.getTerritoryId(), event.getAmount(), event.getDescription()
        );
        databaseManager.asyncInsert(sql);
    }

    public int getQueueSize() {
        return eventQueue.size();
    }

    public long getEventCount() {
        return eventCount;
    }
}
