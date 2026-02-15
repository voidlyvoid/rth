package com.economicengine.commands;

import com.economicengine.core.EconomicEnginePlugin;
import com.hytale.server.api.command.Command;
import com.hytale.server.api.command.CommandSender;

public class EconomyCommand implements Command {
    private final EconomicEnginePlugin plugin;

    public EconomyCommand(EconomicEnginePlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public String getName() {
        return "economy";
    }

    @Override
    public String getDescription() {
        return "Economic system commands";
    }

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        if (args.length == 0) {
            sender.sendMessage("Economy System - v1.0.0");
            sender.sendMessage("/economy status - View economic status");
            sender.sendMessage("/economy market - View market data");
            sender.sendMessage("/economy commodities - List all commodities");
            sender.sendMessage("/economy price <commodity> - Check commodity price");
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "status":
                sender.sendMessage(plugin.getAdminDashboard().getEconomicStatus());
                return true;
            case "market":
                sender.sendMessage("Market data not yet implemented in GUI");
                return true;
            case "commodities":
                StringBuilder sb = new StringBuilder();
                plugin.getEconomicEngine().getAllCommodities().forEach(c ->
                    sb.append(c.getName()).append(": ").append(String.format("%.2f", c.getCurrentPrice())).append("\n")
                );
                sender.sendMessage(sb.toString());
                return true;
            case "price":
                if (args.length < 2) {
                    sender.sendMessage("Usage: /economy price <commodity>");
                    return false;
                }
                String commodityName = String.join(" ", java.util.Arrays.copyOfRange(args, 1, args.length));
                var commodity = plugin.getEconomicEngine().getCommodityByName(commodityName);
                if (commodity != null) {
                    sender.sendMessage(String.format("%s: %.2f (trend: %.1f%%)",
                            commodity.getName(), commodity.getCurrentPrice(), commodity.getPriceTrendPercent()));
                } else {
                    sender.sendMessage("Commodity not found");
                }
                return true;
            default:
                sender.sendMessage("Unknown subcommand");
                return false;
        }
    }
}
