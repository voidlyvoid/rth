package com.economicengine.config;

import org.yaml.snakeyaml.Yaml;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.nio.file.*;
import java.util.*;

public class ConfigManager {
    private static final Logger logger = LoggerFactory.getLogger(ConfigManager.class);
    private Map<String, Object> config;
    private Path configPath;

    public ConfigManager() {
        this.configPath = Paths.get("plugins/EconomicEngine/config.yml");
        this.config = new HashMap<>();
    }

    public void loadConfig() throws IOException {
        Files.createDirectories(configPath.getParent());

        if (Files.notExists(configPath)) {
            createDefaultConfig();
            logger.info("Created default configuration file");
        }

        Yaml yaml = new Yaml();
        try (InputStream input = Files.newInputStream(configPath)) {
            Map<String, Object> loaded = yaml.load(input);
            if (loaded != null) {
                config = loaded;
            }
        }
        logger.info("Configuration loaded from " + configPath);
    }

    public void reloadConfig() throws IOException {
        loadConfig();
        logger.info("Configuration reloaded");
    }

    public void saveConfig() throws IOException {
        Yaml yaml = new Yaml();
        Files.createDirectories(configPath.getParent());
        try (OutputStream output = Files.newOutputStream(configPath)) {
            yaml.dump(config, new OutputStreamWriter(output));
        }
        logger.info("Configuration saved");
    }

    private void createDefaultConfig() throws IOException {
        Map<String, Object> defaults = getDefaultConfig();
        Yaml yaml = new Yaml();
        Files.createDirectories(configPath.getParent());
        try (OutputStream output = Files.newOutputStream(configPath)) {
            yaml.dump(defaults, new OutputStreamWriter(output));
        }
    }

    private Map<String, Object> getDefaultConfig() {
        Map<String, Object> cfg = new HashMap<>();

        // Database configuration
        Map<String, Object> db = new HashMap<>();
        db.put("type", "sqlite");
        db.put("sqlite-path", "plugins/EconomicEngine/data.db");
        db.put("mysql-host", "localhost");
        db.put("mysql-port", 3306);
        db.put("mysql-database", "hytale_economy");
        db.put("mysql-user", "root");
        db.put("mysql-password", "");
        db.put("connection-pool-size", 10);
        cfg.put("database", db);

        // Territory configuration
        Map<String, Object> territory = new HashMap<>();
        territory.put("grid-size", 100);
        territory.put("grid-type", "square");
        territory.put("stability-check-interval-ticks", 1200);
        territory.put("degradation-rate-per-hour", 1.5);
        territory.put("recovery-rate-per-hour", 2.0);
        territory.put("rebellion-threshold", 20);
        territory.put("capture-requirement-multiplier", 1.5);
        cfg.put("territory", territory);

        // Economic configuration
        Map<String, Object> economy = new HashMap<>();
        economy.put("base-price-volatility", 0.15);
        economy.put("supply-shock-multiplier", 2.0);
        economy.put("demand-elasticity", 0.8);
        economy.put("price-history-retention-days", 30);
        economy.put("market-concentration-threshold", 0.6);
        economy.put("inflation-enabled", true);
        economy.put("inflation-target-rate", 0.02);
        economy.put("recession-probability-per-day", 0.05);
        cfg.put("economy", economy);

        // Production configuration
        Map<String, Object> production = new HashMap<>();
        production.put("base-production-rate", 100.0);
        production.put("infrastructure-bonus-per-tier", 0.15);
        production.put("security-bonus-threshold", 70);
        production.put("security-production-boost", 0.20);
        production.put("stability-malus-threshold", 50);
        production.put("stability-production-penalty", 0.10);
        production.put("workforce-participation-min", 0.3);
        production.put("workforce-participation-max", 0.8);
        cfg.put("production", production);

        // Trade configuration
        Map<String, Object> trade = new HashMap<>();
        trade.put("base-transport-cost-per-block", 0.01);
        trade.put("bandit-encounter-base-probability", 0.05);
        trade.put("security-level-reduction-per-point", 0.02);
        trade.put("partial-loss-ratio-on-attack", 0.6);
        trade.put("convoy-interception-damage-max", 0.8);
        trade.put("toll-tax-percent", 0.05);
        cfg.put("trade", trade);

        // Guild configuration
        Map<String, Object> guild = new HashMap<>();
        guild.put("max-members-free", 50);
        guild.put("max-members-premium", 500);
        guild.put("tax-rate-min", 0.0);
        guild.put("tax-rate-max", 0.50);
        guild.put("treasury-daily-maintenance-percent", 0.001);
        guild.put("territory-claim-cost", 10000.0);
        cfg.put("guild", guild);

        // Stability configuration
        Map<String, Object> stability = new HashMap<>();
        stability.put("high-stability-bonus", 1.25);
        stability.put("medium-stability-bonus", 1.0);
        stability.put("low-stability-penalty", 0.75);
        stability.put("infrastructure-quality-weight", 0.25);
        stability.put("trade-flow-weight", 0.25);
        stability.put("security-weight", 0.20);
        stability.put("tax-fairness-weight", 0.15);
        stability.put("player-activity-weight", 0.15);
        cfg.put("stability", stability);

        // Infrastructure configuration
        Map<String, Object> infra = new HashMap<>();
        Map<String, Object> securityUpgrades = new HashMap<>();
        securityUpgrades.put("cost-per-tier", 5000.0);
        securityUpgrades.put("max-tier", 10);
        securityUpgrades.put("security-per-tier", 10);
        infra.put("security", securityUpgrades);
        
        Map<String, Object> industrialUpgrades = new HashMap<>();
        industrialUpgrades.put("cost-per-tier", 8000.0);
        industrialUpgrades.put("max-tier", 10);
        industrialUpgrades.put("production-bonus-per-tier", 0.15);
        infra.put("industrial", industrialUpgrades);
        
        cfg.put("infrastructure", infra);

        // Logging configuration
        Map<String, Object> logging = new HashMap<>();
        logging.put("level", "INFO");
        logging.put("log-all-trades", true);
        logging.put("log-all-production", true);
        logging.put("log-territory-changes", true);
        cfg.put("logging", logging);

        return cfg;
    }

    public String getString(String path, String def) {
        Object value = getByPath(path);
        return value instanceof String ? (String) value : def;
    }

    public int getInt(String path, int def) {
        Object value = getByPath(path);
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        return def;
    }

    public double getDouble(String path, double def) {
        Object value = getByPath(path);
        if (value instanceof Number) {
            return ((Number) value).doubleValue();
        }
        return def;
    }

    public boolean getBoolean(String path, boolean def) {
        Object value = getByPath(path);
        return value instanceof Boolean ? (Boolean) value : def;
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> getSection(String path) {
        Object value = getByPath(path);
        return value instanceof Map ? (Map<String, Object>) value : new HashMap<>();
    }

    @SuppressWarnings("unchecked")
    private Object getByPath(String path) {
        String[] parts = path.split("\\.");
        Object current = config;
        for (String part : parts) {
            if (current instanceof Map) {
                current = ((Map<String, Object>) current).get(part);
            } else {
                return null;
            }
        }
        return current;
    }

    public void set(String path, Object value) {
        String[] parts = path.split("\\.");
        Map<String, Object> current = config;
        for (int i = 0; i < parts.length - 1; i++) {
            String part = parts[i];
            if (!current.containsKey(part)) {
                current.put(part, new HashMap<String, Object>());
            }
            Object next = current.get(part);
            if (next instanceof Map) {
                current = (Map<String, Object>) next;
            }
        }
        current.put(parts[parts.length - 1], value);
    }
}
