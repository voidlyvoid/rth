package com.economicengine.commands;

import com.economicengine.core.EconomicEnginePlugin;
import com.economicengine.trade.Convoy;
import com.hytale.server.api.command.Command;
import com.hytale.server.api.command.CommandSender;

public class TradeCommand implements Command {
    private final EconomicEnginePlugin plugin;

    public TradeCommand(EconomicEnginePlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public String getName() {
        return "trade";
    }

    @Override
    public String getDescription() {
        return "Trade and logistics commands";
    }

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        if (args.length < 1) {
            sender.sendMessage("Trade Commands:");
            sender.sendMessage("/trade convoy <origin_territory> <dest_territory> <commodity> <quantity> <guild_id> - Create convoy");
            sender.sendMessage("/trade convoys - List active convoys");
            sender.sendMessage("/trade routes - Optimized trade routes");
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "convoy":
                if (args.length < 6) {
                    sender.sendMessage("Usage: /trade convoy <origin> <dest> <commodity> <quantity> <guild_id>");
                    return false;
                }
                try {
                    int origin = Integer.parseInt(args[1]);
                    int dest = Integer.parseInt(args[2]);
                    int commodity = Integer.parseInt(args[3]);
                    double quantity = Double.parseDouble(args[4]);
                    int guildId = Integer.parseInt(args[5]);
                    
                    Convoy convoy = plugin.getTradeManager().createConvoy(origin, dest, guildId, commodity, quantity, quantity * 100);
                    sender.sendMessage("Convoy created: " + convoy);
                } catch (Exception e) {
                    sender.sendMessage("Error: " + e.getMessage());
                }
                return true;
                
            case "convoys":
                sender.sendMessage("Active Convoys:");
                int count = 0;
                for (Convoy c : plugin.getTradeManager().getAllConvoys()) {
                    if (c.getStatus() == Convoy.ConvoyStatus.IN_TRANSIT) {
                        sender.sendMessage("  " + c);
                        count++;
                        if (count >= 10) break;
                    }
                }
                sender.sendMessage("Total in transit: " + count);
                return true;
                
            case "routes":
                sender.sendMessage("Trade route optimization is calculated server-side");
                sender.sendMessage("Use convoy commands to establish trading routes");
                return true;
                
            default:
                sender.sendMessage("Unknown subcommand");
                return false;
        }
    }
}
