package com.economicengine.admin;

import com.economicengine.database.DatabaseManager;
import com.economicengine.territory.TerritoryManager;
import com.economicengine.territory.Territory;
import com.economicengine.guild.GuildManager;
import com.economicengine.guild.Guild;
import com.economicengine.economy.EconomicEngine;
import com.economicengine.economy.Commodity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;

public class AdminDashboard {
    private static final Logger logger = LoggerFactory.getLogger(AdminDashboard.class);
    private final DatabaseManager databaseManager;
    private final TerritoryManager territoryManager;
    private final GuildManager guildManager;
    private final EconomicEngine economicEngine;

    public AdminDashboard(DatabaseManager databaseManager, TerritoryManager territoryManager,
                        GuildManager guildManager, EconomicEngine economicEngine) {
        this.databaseManager = databaseManager;
        this.territoryManager = territoryManager;
        this.guildManager = guildManager;
        this.economicEngine = economicEngine;
    }

    public String getTerritoryStatus() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== TERRITORY STATUS ===\n");
        
        int highStability = 0, mediumStability = 0, lowStability = 0;
        for (Territory t : territoryManager.getAllTerritories()) {
            if (t.getStability() >= 75) highStability++;
            else if (t.getStability() >= 50) mediumStability++;
            else lowStability++;
        }

        sb.append(String.format("Total Territories: %d\n", territoryManager.getTerritoryCount()));
        sb.append(String.format("High Stability: %d, Medium: %d, Low: %d\n", highStability, mediumStability, lowStability));
        
        List<Territory> unstable = territoryManager.getUnstableTerritories();
        if (!unstable.isEmpty()) {
            sb.append("\nUnstable Territories:\n");
            for (Territory t : unstable.stream().limit(5).toList()) {
                sb.append(String.format("  Territory %d at (%d,%d): stability=%.1f%%, rebellion_risk=%.1f%%\n",
                        t.getId(), t.getGridX(), t.getGridY(), t.getStability(), t.getRebellionRisk() * 100));
            }
        }

        return sb.toString();
    }

    public String getEconomicStatus() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== ECONOMIC STATUS ===\n");
        
        double totalWealth = economicEngine.getGlobalWealth();
        sb.append(String.format("Global Wealth: %.2f\n", totalWealth));
        sb.append(String.format("In Recession: %b\n", economicEngine.isInRecession()));
        
        sb.append("\nTop Volatile Commodities:\n");
        List<Commodity> volatile_commodities = economicEngine.getAllCommodities().stream()
            .sorted((a, b) -> Double.compare(b.getVolatilityIndex(), a.getVolatilityIndex()))
            .limit(5)
            .toList();

        for (Commodity c : volatile_commodities) {
            sb.append(String.format("  %s: price=%.2f (%.1f%% trend), volatility=%.2f\n",
                    c.getName(), c.getCurrentPrice(), c.getPriceTrendPercent(), c.getVolatilityIndex()));
        }

        return sb.toString();
    }

    public String getGuildStatus() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== GUILD STATUS ===\n");
        sb.append(String.format("Total Guilds: %d\n", guildManager.getGuildCount()));
        
        sb.append("\nTop 10 Wealthiest Guilds:\n");
        List<Guild> wealthy = guildManager.getWealthiestGuilds(10);
        int rank = 1;
        for (Guild g : wealthy) {
            sb.append(String.format("  %d. %s: treasury=%.2f, members=%d\n",
                    rank++, g.getName(), g.getTreasury(), g.getMemberCount()));
        }

        return sb.toString();
    }

    public String getSupplyStatus() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== SUPPLY & DEMAND ===\n");
        
        List<Commodity> shortage = economicEngine.getAllCommodities().stream()
            .filter(c -> c.getSupplyDemandRatio() < 0.5)
            .sorted((a, b) -> Double.compare(a.getSupplyDemandRatio(), b.getSupplyDemandRatio()))
            .toList();

        if (!shortage.isEmpty()) {
            sb.append("Critical Shortages:\n");
            for (Commodity c : shortage.stream().limit(5).toList()) {
                sb.append(String.format("  %s: supply=%.0f, demand=%.0f (%.2f ratio)\n",
                        c.getName(), c.getGlobalSupply(), c.getGlobalDemand(), c.getSupplyDemandRatio()));
            }
        }

        List<Commodity> oversupply = economicEngine.getAllCommodities().stream()
            .filter(c -> c.getSupplyDemandRatio() > 2.0)
            .sorted((a, b) -> Double.compare(b.getSupplyDemandRatio(), a.getSupplyDemandRatio()))
            .toList();

        if (!oversupply.isEmpty()) {
            sb.append("\nOversupply Situations:\n");
            for (Commodity c : oversupply.stream().limit(5).toList()) {
                sb.append(String.format("  %s: supply=%.0f, demand=%.0f (%.2f ratio)\n",
                        c.getName(), c.getGlobalSupply(), c.getGlobalDemand(), c.getSupplyDemandRatio()));
            }
        }

        return sb.toString();
    }

    public void generateFullReport() {
        logger.info("\n" + getTerritoryStatus());
        logger.info("\n" + getEconomicStatus());
        logger.info("\n" + getGuildStatus());
        logger.info("\n" + getSupplyStatus());
    }

    public String getHeatmapData(String type) {
        switch (type.toLowerCase()) {
            case "stability":
                return generateStabilityHeatmap();
            case "security":
                return generateSecurityHeatmap();
            case "production":
                return generateProductionHeatmap();
            default:
                return "Unknown heatmap type";
        }
    }

    private String generateStabilityHeatmap() {
        // Returns data suitable for map visualization
        StringBuilder sb = new StringBuilder();
        for (Territory t : territoryManager.getAllTerritories().stream().limit(100).toList()) {
            sb.append(t.getGridX()).append(",").append(t.getGridY()).append(",")
              .append((int)t.getStability()).append("\n");
        }
        return sb.toString();
    }

    private String generateSecurityHeatmap() {
        StringBuilder sb = new StringBuilder();
        for (Territory t : territoryManager.getAllTerritories().stream().limit(100).toList()) {
            sb.append(t.getGridX()).append(",").append(t.getGridY()).append(",")
              .append((int)t.getSecurity()).append("\n");
        }
        return sb.toString();
    }

    private String generateProductionHeatmap() {
        StringBuilder sb = new StringBuilder();
        for (Territory t : territoryManager.getAllTerritories().stream().limit(100).toList()) {
            sb.append(t.getGridX()).append(",").append(t.getGridY()).append(",")
              .append((int)(t.getProductivityMultiplier() * 100)).append("\n");
        }
        return sb.toString();
    }
}
