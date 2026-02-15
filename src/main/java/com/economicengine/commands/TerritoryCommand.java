package com.economicengine.commands;

import com.economicengine.core.EconomicEnginePlugin;
import com.economicengine.territory.Territory;
import com.hytale.server.api.command.Command;
import com.hytale.server.api.command.CommandSender;

public class TerritoryCommand implements Command {
    private final EconomicEnginePlugin plugin;

    public TerritoryCommand(EconomicEnginePlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public String getName() {
        return "territory";
    }

    @Override
    public String getDescription() {
        return "Territory management commands";
    }

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        if (args.length < 1) {
            sender.sendMessage("Territory Commands:");
            sender.sendMessage("/territory status - View territory status");
            sender.sendMessage("/territory claim <x> <y> <guild_id> - Claim territory");
            sender.sendMessage("/territory info <x> <y> - Territory info");
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "status":
                sender.sendMessage(plugin.getAdminDashboard().getTerritoryStatus());
                return true;
                
            case "claim":
                if (args.length < 4) {
                    sender.sendMessage("Usage: /territory claim <x> <y> <guild_id>");
                    return false;
                }
                try {
                    int x = Integer.parseInt(args[1]);
                    int y = Integer.parseInt(args[2]);
                    int guildId = Integer.parseInt(args[3]);
                    Territory t = plugin.getTerritoryManager().getOrCreateTerritory(x, y);
                    plugin.getTerritoryManager().claimTerritory(t, guildId, 10000);
                    sender.sendMessage("Territory claimed successfully");
                } catch (Exception e) {
                    sender.sendMessage("Error: " + e.getMessage());
                }
                return true;
                
            case "info":
                if (args.length < 3) {
                    sender.sendMessage("Usage: /territory info <x> <y>");
                    return false;
                }
                try {
                    int x = Integer.parseInt(args[1]);
                    int y = Integer.parseInt(args[2]);
                    Territory t = plugin.getTerritoryManager().getTerritoryAt(x, y);
                    if (t == null) {
                        sender.sendMessage("Territory not found");
                        return false;
                    }
                    sender.sendMessage(String.format(
                        "Territory (%d,%d): owner=%d, stability=%.1f%%, security=%.1f%%, " +
                        "infra_tier=%d, tax=%.1f%%, conflict=%s",
                        x, y, t.getOwnerGuildId(), t.getStability(), t.getSecurity(),
                        t.getInfrastructureTier(), t.getTaxRate() * 100, t.getConflictState()
                    ));
                } catch (Exception e) {
                    sender.sendMessage("Error: " + e.getMessage());
                }
                return true;
                
            default:
                sender.sendMessage("Unknown subcommand");
                return false;
        }
    }
}
