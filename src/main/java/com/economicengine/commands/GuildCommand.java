package com.economicengine.commands;

import com.economicengine.core.EconomicEnginePlugin;
import com.economicengine.guild.Guild;
import com.hytale.server.api.command.Command;
import com.hytale.server.api.command.CommandSender;

public class GuildCommand implements Command {
    private final EconomicEnginePlugin plugin;

    public GuildCommand(EconomicEnginePlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public String getName() {
        return "guild";
    }

    @Override
    public String getDescription() {
        return "Guild management commands";
    }

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        if (args.length < 1) {
            sender.sendMessage("Guild Commands:");
            sender.sendMessage("/guild create <name> - Create guild");
            sender.sendMessage("/guild info <name> - Guild info");
            sender.sendMessage("/guild members <name> - List members");
            sender.sendMessage("/guild wealth - Top wealthiest guilds");
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "create":
                if (args.length < 2) {
                    sender.sendMessage("Usage: /guild create <name>");
                    return false;
                }
                try {
                    String name = String.join(" ", java.util.Arrays.copyOfRange(args, 1, args.length));
                    String founderUuid = sender.getName(); // You'd get actual UUID from player
                    Guild guild = plugin.getGuildManager().createGuild(name, founderUuid);
                    sender.sendMessage("Guild created: " + guild.getName());
                } catch (Exception e) {
                    sender.sendMessage("Error creating guild: " + e.getMessage());
                }
                return true;
                
            case "info":
                if (args.length < 2) {
                    sender.sendMessage("Usage: /guild info <name>");
                    return false;
                }
                String searchName = String.join(" ", java.util.Arrays.copyOfRange(args, 1, args.length));
                Guild guild = plugin.getGuildManager().getGuildByName(searchName);
                if (guild == null) {
                    sender.sendMessage("Guild not found");
                    return false;
                }
                sender.sendMessage(String.format(
                    "Guild: %s\nMembers: %d/%d\nTreasury: %.2f\nTax Rate: %.1f%%\nFounded: %s",
                    guild.getName(), guild.getMemberCount(), guild.getMaxMembers(),
                    guild.getTreasury(), guild.getTaxRate() * 100,
                    new java.util.Date(guild.getCreatedAt()).toString()
                ));
                return true;
                
            case "members":
                if (args.length < 2) {
                    sender.sendMessage("Usage: /guild members <name>");
                    return false;
                }
                searchName = String.join(" ", java.util.Arrays.copyOfRange(args, 1, args.length));
                guild = plugin.getGuildManager().getGuildByName(searchName);
                if (guild == null) {
                    sender.sendMessage("Guild not found");
                    return false;
                }
                sender.sendMessage("Guild: " + guild.getName());
                for (String member : guild.getAllMembers()) {
                    sender.sendMessage("  - " + member + " (" + guild.getMemberRole(member) + ")");
                }
                return true;
                
            case "wealth":
                sender.sendMessage("Top Wealthiest Guilds:");
                int rank = 1;
                for (Guild g : plugin.getGuildManager().getWealthiestGuilds(10)) {
                    sender.sendMessage(String.format("  %d. %s: %.2f", rank++, g.getName(), g.getTreasury()));
                }
                return true;
                
            default:
                sender.sendMessage("Unknown subcommand");
                return false;
        }
    }
}
