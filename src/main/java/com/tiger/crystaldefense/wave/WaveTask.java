package com.tiger.crystaldefense.wave;

import com.tiger.crystaldefense.model.Arena;
import com.tiger.crystaldefense.CrystalDefense;
import org.bukkit.scheduler.BukkitRunnable;

public class WaveTask extends BukkitRunnable {
    private final CrystalDefense plugin;
    private final Arena arena;
    private int currentWave;

    public WaveTask(CrystalDefense plugin, Arena arena, int startWave) {
        this.plugin = plugin;
        this.arena = arena;
        this.currentWave = startWave;
    }

    @Override
    public void run() {
        if (!arena.isRunning()) {
            cancel();
            return;
        }

        // Spawn da wave
        plugin.getWaves().spawnWave(arena, currentWave);

        // Avança para a próxima wave
        currentWave++;
        arena.setCurrentWave(currentWave);

        // Se for wave de boss
        if (plugin.getWaves().isBossWave(currentWave)) {
            plugin.getLogger().info("Wave " + currentWave + " é de BOSS!");
            // chamar spawn do boss futuramente
        }
    }
}
