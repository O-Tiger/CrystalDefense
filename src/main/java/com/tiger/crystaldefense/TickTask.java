package com.tiger.crystaldefense;

public class TickTask {
    private final CrystalDefense plugin;
    private final int interval;
    private int taskId;

    public TickTask(CrystalDefense plugin, int interval) {
        this.plugin = plugin;
        this.interval = interval;
    }

    public void start() {
        this.taskId = plugin.getServer().getScheduler().scheduleSyncRepeatingTask(plugin, this::tick, 0L, interval);
    }

    public void stop() {
        plugin.getServer().getScheduler().cancelTask(taskId);
    }

    private void tick() {
        // lógica atual
    }
}
