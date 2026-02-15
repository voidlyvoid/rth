package com.hytale.server.api.command;

public interface CommandSender {
    void sendMessage(String message);
    String getName();
}
