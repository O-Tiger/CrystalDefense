package com.tiger.crystaldefense.wave;

import com.tiger.crystaldefense.model.Arena;
import com.tiger.crystaldefense.CrystalDefense;

import org.bukkit.entity.Player;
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
        plugin.getWaves().spawnWave(arena, currentWave);
        currentWave++;
        arena.setCurrentWave(currentWave);

        if (plugin.getWaves().isBossWave(currentWave)) {
            plugin.getLogger().info("Wave " + currentWave + " é de BOSS!");

        }
    }

    public void rewardWave(Arena arena, int waveIndex) {
        var wave = plugin.getWaves().getWave(waveIndex);
        if (wave == null)
            return;

        int reward = wave.getRewardPoints();
        for (Player p : arena.getPlayers()) {
            plugin.getPoints().add(p, reward);
            plugin.getMessages().send(p, "wave-points", arena);
        }
    }

}
