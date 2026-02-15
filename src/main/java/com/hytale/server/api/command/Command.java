package com.hytale.server.api.command;

public interface Command {
    boolean execute(CommandSender sender, String[] args);
}
