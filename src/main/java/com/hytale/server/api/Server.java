// Hytale Server API Stubs for compilation
// These are replaced by actual Hytale API at runtime

package com.hytale.server.api;

public class Server {
    private static Server instance;
    public static Server getInstance() { return instance; }
    public String getVersion() { return "0.1.0"; }
}
