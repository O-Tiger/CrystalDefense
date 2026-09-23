package com.tiger.crystaldefense.game;

import com.tiger.crystaldefense.CrystalDefense;
import com.tiger.crystaldefense.crystal.Crystal;
import com.tiger.crystaldefense.model.Arena;

public class GameController {
    private final CrystalDefense plugin;

    public GameController(CrystalDefense plugin) {
        this.plugin = plugin;

    }

    // iniciar uma wave específica
    public void startWave(Arena arena, int wave) {
        if (arena.getCrystal() == null || arena.getCrystal().isDead()) {
            Crystal c = Crystal.spawnCrystal(plugin, arena);
            if (c != null) {
                arena.setCrystal(c);
            }
        }
        arena.getOrCreateCrystalTarget();
        arena.start(wave);
        plugin.getWaves().spawnWave(arena, wave);
        plugin.getLogger().info("Wave " + wave + " iniciada na arena " + arena.getId());
    }

    // parar uma arena
    public void stop(Arena arena) {
        arena.stop();
    }

    // avançar para a próxima wave
    public void nextWave(Arena arena) {
        int next = arena.getCurrentWave() + 1;
        startWave(arena, next);
    }
}
