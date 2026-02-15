package com.economicengine.commands;

import com.economicengine.core.EconomicEnginePlugin;
import com.hytale.server.api.command.Command;
import com.hytale.server.api.command.CommandSender;

public class DashboardCommand implements Command {
    private final EconomicEnginePlugin plugin;

    public DashboardCommand(EconomicEnginePlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public String getName() {
        return "ecodash";
    }

    @Override
    public String getDescription() {
        return "View economic dashboard";
    }

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        if (!sender.hasPermission("economic.view.dashboard")) {
            sender.sendMessage("You do not have permission to view dashboard");
            return false;
        }

        if (args.length == 0) {
            sender.sendMessage("Dashboard Views:");
            sender.sendMessage("/ecodash economy - Economic overview");
            sender.sendMessage("/ecodash territory - Territory heatmap");
            sender.sendMessage("/ecodash supply - Supply and demand");
            sender.sendMessage("/ecodash guilds - Guild rankings");
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "economy":
                sender.sendMessage(plugin.getAdminDashboard().getEconomicStatus());
                return true;
            case "territory":
                sender.sendMessage(plugin.getAdminDashboard().getTerritoryStatus());
                return true;
            case "supply":
                sender.sendMessage(plugin.getAdminDashboard().getSupplyStatus());
                return true;
            case "guilds":
                sender.sendMessage(plugin.getAdminDashboard().getGuildStatus());
                return true;
            default:
                sender.sendMessage("Unknown dashboard view");
                return false;
        }
    }
}
