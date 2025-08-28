package com.tiger.crystaldefense;

import org.bukkit.scheduler.BukkitRunnable;

public class TickTask extends BukkitRunnable {
    private final CrystalDefense plugin;

    public TickTask(CrystalDefense plugin) {
        this.plugin = plugin;
    }

    @Override
    public void run() {
        // Chamado a cada tick (~50ms)
        // Exemplo: atualizar arenas em andamento
        if (plugin.getArenas() != null) {
            plugin.getArenas().tick();
        }
    }

    public void start() {
        this.runTaskTimer(plugin, 1L, 1L); // 1 tick de delay, roda a cada tick
    }

    public void stop() {
        this.cancel();
    }
}
