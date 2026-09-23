package com.tiger.crystaldefense.crystal;

import com.tiger.crystaldefense.CrystalDefense;
import com.tiger.crystaldefense.model.Arena;

public class CrystalManager {
    private final CrystalDefense plugin;

    public CrystalManager(CrystalDefense plugin) {
        this.plugin = plugin;
    }

    public Crystal spawnCrystal(Arena arena) {
        if (arena.getCrystalLoc() == null)
            return null;

        Crystal crystal = Crystal.spawnCrystal(plugin, arena);
        return crystal;
    }

    public void damageCrystal(Arena arena, double amount) {

        if (arena.hasCrystal()) {
            arena.getCrystal().damage(amount);
        } else {
            arena.setCrystalHealth(arena.getCrystalHealth() - amount);
        }

        arena.updateCrystalName();
        if (arena.getCrystalHealth() <= 0) {
            arena.stop();
        }
    }

}
