package com.hytale.server.api.scheduler;

public interface Scheduler {
    void runTask(String name, Runnable runnable);
    void runAsyncTask(String name, Runnable runnable);
    void scheduleRepeatingTask(String name, Runnable runnable, long interval);
}
