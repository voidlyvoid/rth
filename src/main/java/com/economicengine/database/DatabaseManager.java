package com.economicengine.database;

import com.economicengine.config.ConfigManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.concurrent.*;

public class DatabaseManager {
    private static final Logger logger = LoggerFactory.getLogger(DatabaseManager.class);
    private final ConfigManager configManager;
    private final BlockingQueue<String> asyncInsertQueue = new LinkedBlockingQueue<>(10000);
    private Connection sqliteConnection;
    private Connection mysqlConnection;
    private ExecutorService asyncWriter;
    private volatile boolean initialized = false;

    public DatabaseManager(ConfigManager configManager) {
        this.configManager = configManager;
    }

    public synchronized void initialize() throws SQLException {
        String dbType = configManager.getString("database.type", "sqlite");

        if ("sqlite".equalsIgnoreCase(dbType)) {
            initializeSQLite();
        } else if ("mysql".equalsIgnoreCase(dbType)) {
            initializeMySQL();
        }

        createTables();
        asyncWriter = Executors.newSingleThreadExecutor(r -> {
            Thread t = new Thread(r, "EconomicEngine-AsyncWriter");
            t.setDaemon(true);
            return t;
        });

        startAsyncWriter();
        initialized = true;
        logger.info("Database initialized successfully");
    }

    private void initializeSQLite() throws SQLException {
        String path = configManager.getString("database.sqlite-path", "plugins/EconomicEngine/data.db");
        sqliteConnection = DriverManager.getConnection("jdbc:sqlite:" + path);
        sqliteConnection.setAutoCommit(false);
        logger.info("Connected to SQLite database at " + path);
    }

    private void initializeMySQL() throws SQLException {
        String host = configManager.getString("database.mysql-host", "localhost");
        int port = configManager.getInt("database.mysql-port", 3306);
        String database = configManager.getString("database.mysql-database", "hytale_economy");
        String user = configManager.getString("database.mysql-user", "root");
        String password = configManager.getString("database.mysql-password", "");

        String url = String.format("jdbc:mysql://%s:%d/%s", host, port, database);
        mysqlConnection = DriverManager.getConnection(url, user, password);
        mysqlConnection.setAutoCommit(false);
        logger.info("Connected to MySQL database at " + host + ":" + port);
    }

    private void createTables() throws SQLException {
        executeBatch(new String[]{
            "CREATE TABLE IF NOT EXISTS territories (" +
            "  id INTEGER PRIMARY KEY," +
            "  grid_x INTEGER NOT NULL," +
            "  grid_y INTEGER NOT NULL," +
            "  owner_guild_id INTEGER," +
            "  stability REAL DEFAULT 100.0," +
            "  security REAL DEFAULT 50.0," +
            "  infrastructure_tier INTEGER DEFAULT 1," +
            "  tax_rate REAL DEFAULT 0.10," +
            "  production_multiplier REAL DEFAULT 1.0," +
            "  trade_connectivity REAL DEFAULT 0.5," +
            "  corruption_index REAL DEFAULT 0.0," +
            "  rebellion_risk REAL DEFAULT 0.0," +
            "  conflict_state TEXT DEFAULT 'PEACE'," +
            "  last_updated LONG DEFAULT 0," +
            "  created_at LONG DEFAULT 0," +
            "  UNIQUE(grid_x, grid_y))",

            "CREATE TABLE IF NOT EXISTS guilds (" +
            "  id INTEGER PRIMARY KEY," +
            "  name TEXT UNIQUE NOT NULL," +
            "  founder_uuid TEXT NOT NULL," +
            "  treasury REAL DEFAULT 0.0," +
            "  tax_rate REAL DEFAULT 0.10," +
            "  member_count INTEGER DEFAULT 0," +
            "  max_members INTEGER DEFAULT 50," +
            "  created_at LONG DEFAULT 0," +
            "  archived BOOLEAN DEFAULT FALSE)",

            "CREATE TABLE IF NOT EXISTS guild_members (" +
            "  id INTEGER PRIMARY KEY," +
            "  guild_id INTEGER NOT NULL," +
            "  player_uuid TEXT NOT NULL," +
            "  role TEXT DEFAULT 'MEMBER'," +
            "  joined_at LONG DEFAULT 0," +
            "  FOREIGN KEY(guild_id) REFERENCES guilds(id)," +
            "  UNIQUE(guild_id, player_uuid))",

            "CREATE TABLE IF NOT EXISTS commodities (" +
            "  id INTEGER PRIMARY KEY," +
            "  name TEXT UNIQUE NOT NULL," +
            "  base_value REAL NOT NULL," +
            "  current_price REAL NOT NULL," +
            "  scarcity_index REAL DEFAULT 1.0," +
            "  volatility_index REAL DEFAULT 0.15," +
            "  global_supply REAL DEFAULT 0.0," +
            "  global_demand REAL DEFAULT 0.0," +
            "  price_history TEXT," +
            "  last_updated LONG DEFAULT 0)",

            "CREATE TABLE IF NOT EXISTS territory_commodities (" +
            "  id INTEGER PRIMARY KEY," +
            "  territory_id INTEGER NOT NULL," +
            "  commodity_id INTEGER NOT NULL," +
            "  stored_amount REAL DEFAULT 0.0," +
            "  production_rate REAL DEFAULT 0.0," +
            "  FOREIGN KEY(territory_id) REFERENCES territories(id)," +
            "  FOREIGN KEY(commodity_id) REFERENCES commodities(id)," +
            "  UNIQUE(territory_id, commodity_id))",

            "CREATE TABLE IF NOT EXISTS trades (" +
            "  id INTEGER PRIMARY KEY," +
            "  seller_guild_id INTEGER NOT NULL," +
            "  buyer_guild_id INTEGER NOT NULL," +
            "  commodity_id INTEGER NOT NULL," +
            "  quantity REAL NOT NULL," +
            "  unit_price REAL NOT NULL," +
            "  total_value REAL NOT NULL," +
            "  completed_at LONG DEFAULT 0," +
            "  status TEXT DEFAULT 'COMPLETED'," +
            "  FOREIGN KEY(seller_guild_id) REFERENCES guilds(id)," +
            "  FOREIGN KEY(buyer_guild_id) REFERENCES guilds(id)," +
            "  FOREIGN KEY(commodity_id) REFERENCES commodities(id))",

            "CREATE TABLE IF NOT EXISTS market_orders (" +
            "  id INTEGER PRIMARY KEY," +
            "  guild_id INTEGER NOT NULL," +
            "  commodity_id INTEGER NOT NULL," +
            "  order_type TEXT NOT NULL," +
            "  quantity REAL NOT NULL," +
            "  unit_price REAL NOT NULL," +
            "  filled_quantity REAL DEFAULT 0.0," +
            "  created_at LONG DEFAULT 0," +
            "  expires_at LONG DEFAULT 0," +
            "  status TEXT DEFAULT 'ACTIVE'," +
            "  FOREIGN KEY(guild_id) REFERENCES guilds(id)," +
            "  FOREIGN KEY(commodity_id) REFERENCES commodities(id))",

            "CREATE TABLE IF NOT EXISTS production_nodes (" +
            "  id INTEGER PRIMARY KEY," +
            "  territory_id INTEGER NOT NULL," +
            "  node_type TEXT NOT NULL," +
            "  commodity_id INTEGER NOT NULL," +
            "  base_production_rate REAL NOT NULL," +
            "  current_efficiency REAL DEFAULT 1.0," +
            "  active_workers INTEGER DEFAULT 0," +
            "  last_production_tick LONG DEFAULT 0," +
            "  FOREIGN KEY(territory_id) REFERENCES territories(id)," +
            "  FOREIGN KEY(commodity_id) REFERENCES commodities(id))",

            "CREATE TABLE IF NOT EXISTS convoys (" +
            "  id INTEGER PRIMARY KEY," +
            "  origin_territory_id INTEGER NOT NULL," +
            "  destination_territory_id INTEGER NOT NULL," +
            "  guild_id INTEGER NOT NULL," +
            "  commodity_id INTEGER NOT NULL," +
            "  quantity REAL NOT NULL," +
            "  cargo_value REAL NOT NULL," +
            "  escort_strength INTEGER DEFAULT 0," +
            "  status TEXT DEFAULT 'IN_TRANSIT'," +
            "  created_at LONG DEFAULT 0," +
            "  FOREIGN KEY(origin_territory_id) REFERENCES territories(id)," +
            "  FOREIGN KEY(destination_territory_id) REFERENCES territories(id)," +
            "  FOREIGN KEY(guild_id) REFERENCES guilds(id)," +
            "  FOREIGN KEY(commodity_id) REFERENCES commodities(id))",

            "CREATE TABLE IF NOT EXISTS transaction_log (" +
            "  id INTEGER PRIMARY KEY," +
            "  timestamp LONG NOT NULL," +
            "  event_type TEXT NOT NULL," +
            "  guild_id INTEGER," +
            "  territory_id INTEGER," +
            "  amount REAL," +
            "  description TEXT," +
            "  INDEX idx_guild (guild_id)," +
            "  INDEX idx_time (timestamp))",

            "CREATE TABLE IF NOT EXISTS anomalies (" +
            "  id INTEGER PRIMARY KEY," +
            "  anomaly_type TEXT NOT NULL," +
            "  severity TEXT NOT NULL," +
            "  target_id TEXT," +
            "  description TEXT," +
            "  detected_at LONG DEFAULT 0," +
            "  resolved BOOLEAN DEFAULT FALSE," +
            "  resolver_notes TEXT)"
        });
        logger.info("All database tables created/verified");
    }

    public void executeBatch(String[] sqlStatements) throws SQLException {
        Connection conn = getConnection();
        try (Statement stmt = conn.createStatement()) {
            for (String sql : sqlStatements) {
                stmt.addBatch(sql);
            }
            stmt.executeBatch();
            conn.commit();
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        }
    }

    public synchronized void asyncInsert(String sql) {
        try {
            asyncInsertQueue.offer(sql);
        } catch (Exception e) {
            logger.error("Failed to queue async insert", e);
        }
    }

    private void startAsyncWriter() {
        asyncWriter.submit(() -> {
            while (!Thread.interrupted()) {
                try {
                    String sql = asyncInsertQueue.poll(1, TimeUnit.SECONDS);
                    if (sql != null) {
                        try (Statement stmt = getConnection().createStatement()) {
                            stmt.execute(sql);
                            getConnection().commit();
                        }
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                } catch (Exception e) {
                    logger.error("Error in async write", e);
                }
            }
        });
    }

    public synchronized Connection getConnection() throws SQLException {
        if (sqliteConnection != null && !sqliteConnection.isClosed()) {
            return sqliteConnection;
        }
        if (mysqlConnection != null && !mysqlConnection.isClosed()) {
            return mysqlConnection;
        }
        throw new SQLException("No database connection available");
    }

    public synchronized void closeConnections() {
        try {
            if (sqliteConnection != null) sqliteConnection.close();
            if (mysqlConnection != null) mysqlConnection.close();
            if (asyncWriter != null) {
                asyncWriter.shutdown();
                asyncWriter.awaitTermination(10, TimeUnit.SECONDS);
            }
        } catch (Exception e) {
            logger.error("Error closing database connections", e);
        }
    }

    public synchronized void saveAllState() throws SQLException {
        Connection conn = getConnection();
        conn.commit();
        logger.info("All database state committed");
    }

    public boolean isInitialized() {
        return initialized;
    }
}
