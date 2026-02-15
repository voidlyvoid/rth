package com.economicengine.core;

import com.economicengine.config.ConfigManager;
import com.economicengine.database.DatabaseManager;
import com.economicengine.economy.EconomicEngine;
import com.economicengine.territory.TerritoryManager;
import com.economicengine.guild.GuildManager;
import com.economicengine.trade.TradeManager;
import com.economicengine.production.ProductionManager;
import com.economicengine.stability.StabilityEngine;
import com.economicengine.events.EventBatchProcessor;
import com.economicengine.antiexploit.AnomalyDetector;
import com.economicengine.admin.AdminDashboard;
import com.economicengine.commands.*;
import com.hytale.server.api.Server;
import com.hytale.server.api.plugin.Plugin;
import com.hytale.server.api.scheduler.Scheduler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.concurrent.*;

public class EconomicEnginePlugin implements Plugin {
    private static final Logger logger = LoggerFactory.getLogger(EconomicEnginePlugin.class);
    private static EconomicEnginePlugin instance;

    private final Map<String, Object> systemManagers = new ConcurrentHashMap<>();
    private ConfigManager configManager;
    private DatabaseManager databaseManager;
    private EconomicEngine economicEngine;
    private TerritoryManager territoryManager;
    private GuildManager guildManager;
    private TradeManager tradeManager;
    private ProductionManager productionManager;
    private StabilityEngine stabilityEngine;
    private EventBatchProcessor eventBatchProcessor;
    private AnomalyDetector anomalyDetector;
    private AdminDashboard adminDashboard;
    private ScheduledExecutorService executorService;
    private volatile boolean running = false;

    @Override
    public void onEnable(Server server) {
        instance = this;
        logger.info("=== Persistent Economic Civilization Engine v1.0.0 Loading ===");

        try {
            executorService = Executors.newScheduledThreadPool(8, r -> {
                Thread t = new Thread(r, "EconomicEngine-Worker");
                t.setDaemon(true);
                return t;
            });

            initializeManagers(server);
            registerCommands(server);
            registerEventListeners(server);
            scheduleTickTasks(server);
            running = true;

            logger.info("Economic Engine fully initialized. System ready.");
            logger.info("Territory count: " + territoryManager.getTerritoryCount());
            logger.info("Active guilds: " + guildManager.getGuildCount());
        } catch (Exception e) {
            logger.error("CRITICAL: Failed to initialize Economic Engine", e);
            running = false;
            onDisable(server);
        }
    }

    @Override
    public void onDisable(Server server) {
        logger.info("=== Persistent Economic Civilization Engine Shutting Down ===");
        running = false;

        try {
            if (databaseManager != null) {
                logger.info("Persisting all state to database...");
                databaseManager.saveAllState();
                databaseManager.closeConnections();
            }

            if (executorService != null) {
                executorService.shutdown();
                if (!executorService.awaitTermination(30, TimeUnit.SECONDS)) {
                    executorService.shutdownNow();
                }
            }

            systemManagers.clear();
            logger.info("Economic Engine shutdown complete.");
        } catch (Exception e) {
            logger.error("Error during shutdown", e);
        }
    }

    private void initializeManagers(Server server) throws Exception {
        logger.info("Initializing configuration...");
        configManager = new ConfigManager();
        configManager.loadConfig();

        logger.info("Initializing database...");
        databaseManager = new DatabaseManager(configManager);
        databaseManager.initialize();

        logger.info("Initializing game systems...");
        territoryManager = new TerritoryManager(databaseManager, configManager);
        guildManager = new GuildManager(databaseManager, configManager);
        productionManager = new ProductionManager(databaseManager, configManager, territoryManager);
        stabilityEngine = new StabilityEngine(databaseManager, configManager, territoryManager, productionManager);
        economicEngine = new EconomicEngine(databaseManager, configManager, territoryManager, productionManager);
        tradeManager = new TradeManager(databaseManager, configManager, economicEngine, territoryManager);
        eventBatchProcessor = new EventBatchProcessor(databaseManager);
        anomalyDetector = new AnomalyDetector(databaseManager, configManager);
        adminDashboard = new AdminDashboard(databaseManager, territoryManager, guildManager, economicEngine);

        registerManager("territory", territoryManager);
        registerManager("guild", guildManager);
        registerManager("economic", economicEngine);
        registerManager("production", productionManager);
        registerManager("trade", tradeManager);
        registerManager("stability", stabilityEngine);
        registerManager("event", eventBatchProcessor);
    }

    private void registerCommands(Server server) {
        logger.info("Registering commands...");
        server.getCommandManager().register(new EconomyCommand(this));
        server.getCommandManager().register(new TerritoryCommand(this));
        server.getCommandManager().register(new GuildCommand(this));
        server.getCommandManager().register(new TradeCommand(this));
        server.getCommandManager().register(new AdminCommand(this));
        server.getCommandManager().register(new DashboardCommand(this));
    }

    private void registerEventListeners(Server server) {
        logger.info("Registering event listeners...");
        server.getEventManager().registerListener(eventBatchProcessor);
    }

    private void scheduleTickTasks(Server server) {
        Scheduler scheduler = server.getScheduler();

        scheduler.scheduleRepeatingTask(() -> {
            if (!running) return;
            try {
                eventBatchProcessor.processBatch();
            } catch (Exception e) {
                logger.error("Error in event batch processing", e);
            }
        }, 100, 100); // Every 5 seconds at 20 ticks/second

        scheduler.scheduleRepeatingTask(() -> {
            if (!running) return;
            executorService.submit(() -> {
                try {
                    economicEngine.recalculatePrices();
                } catch (Exception e) {
                    logger.error("Error recalculating prices", e);
                }
            });
        }, 600, 600); // Every 30 seconds

        scheduler.scheduleRepeatingTask(() -> {
            if (!running) return;
            executorService.submit(() -> {
                try {
                    stabilityEngine.recalculateAllStability();
                } catch (Exception e) {
                    logger.error("Error recalculating stability", e);
                }
            });
        }, 1200, 1200); // Every 60 seconds

        scheduler.scheduleRepeatingTask(() -> {
            if (!running) return;
            executorService.submit(() -> {
                try {
                    productionManager.processProduction();
                } catch (Exception e) {
                    logger.error("Error processing production", e);
                }
            });
        }, 2400, 2400); // Every 2 minutes

        scheduler.scheduleRepeatingTask(() -> {
            if (!running) return;
            executorService.submit(() -> {
                try {
                    anomalyDetector.scanForAnomalies();
                } catch (Exception e) {
                    logger.error("Error scanning for anomalies", e);
                }
            });
        }, 6000, 6000); // Every 5 minutes
    }

    public void registerManager(String key, Object manager) {
        systemManagers.put(key, manager);
    }

    public <T> T getManager(String key, Class<T> type) {
        Object manager = systemManagers.get(key);
        if (manager != null && type.isInstance(manager)) {
            return type.cast(manager);
        }
        return null;
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public DatabaseManager getDatabaseManager() {
        return databaseManager;
    }

    public EconomicEngine getEconomicEngine() {
        return economicEngine;
    }

    public TerritoryManager getTerritoryManager() {
        return territoryManager;
    }

    public GuildManager getGuildManager() {
        return guildManager;
    }

    public TradeManager getTradeManager() {
        return tradeManager;
    }

    public ProductionManager getProductionManager() {
        return productionManager;
    }

    public StabilityEngine getStabilityEngine() {
        return stabilityEngine;
    }

    public EventBatchProcessor getEventBatchProcessor() {
        return eventBatchProcessor;
    }

    public AnomalyDetector getAnomalyDetector() {
        return anomalyDetector;
    }

    public AdminDashboard getAdminDashboard() {
        return adminDashboard;
    }

    public static EconomicEnginePlugin getInstance() {
        return instance;
    }

    public ScheduledExecutorService getExecutorService() {
        return executorService;
    }

    public boolean isRunning() {
        return running;
    }
}
