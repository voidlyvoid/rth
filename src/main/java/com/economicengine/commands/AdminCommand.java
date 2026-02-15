package com.economicengine.commands;

import com.economicengine.core.EconomicEnginePlugin;
import com.hytale.server.api.command.Command;
import com.hytale.server.api.command.CommandSender;

public class AdminCommand implements Command {
    private final EconomicEnginePlugin plugin;

    public AdminCommand(EconomicEnginePlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public String getName() {
        return "ecoadmin";
    }

    @Override
    public String getDescription() {
        return "Economic system administration";
    }

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        if (!sender.hasPermission("economic.admin")) {
            sender.sendMessage("You do not have permission");
            return false;
        }

        if (args.length < 1) {
            sender.sendMessage("Admin Commands:");
            sender.sendMessage("/ecoadmin reload - Reload configuration");
            sender.sendMessage("/ecoadmin report - Generate full economy report");
            sender.sendMessage("/ecoadmin freeze <commodity_id> - Freeze commodity");
           sender.sendMessage("/ecoadmin anomalies - List detected anomalies");
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "reload":
                try {
                    plugin.getConfigManager().reloadConfig();
                    sender.sendMessage("Configuration reloaded successfully");
                } catch (Exception e) {
                    sender.sendMessage("Error reloading config: " + e.getMessage());
                }
                return true;
                
            case "report":
                plugin.getAdminDashboard().generateFullReport();
                sender.sendMessage("Report generated (see console)");
                return true;
                
            case "freeze":
                if (args.length < 2) {
                    sender.sendMessage("Usage: /ecoadmin freeze <commodity_id>");
                    return false;
                }
                try {
                    int commodityId = Integer.parseInt(args[1]);
                    plugin.getAnomalyDetector().freezeCommodity(commodityId);
                    sender.sendMessage("Commodity " + commodityId + " frozen");
                } catch (Exception e) {
                    sender.sendMessage("Error: " + e.getMessage());
                }
                return true;
                
            case "anomalies":
                sender.sendMessage("Detected Anomalies:");
                for (var anomaly : plugin.getAnomalyDetector().getDetectedAnomalies()) {
                    sender.sendMessage("  [" + anomaly.getSeverity() + "] " + anomaly.getType() + 
                        ": " + anomaly.getDescription());
                }
                return true;
                
            default:
                sender.sendMessage("Unknown subcommand");
                return false;
        }
    }
}
