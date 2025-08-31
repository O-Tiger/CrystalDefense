package com.tiger.crystaldefense.crystal;

import org.bukkit.Location;
import org.bukkit.entity.EnderCrystal;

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
        arena.setCrystal(crystal);
        return crystal;
    }

    public void damageCrystal(Arena arena, double amount) {
        if (arena.hasCrystal()) {
            arena.getCrystal().damage(amount);
            if (arena.getCrystal().isDead()) {
                arena.stop();
            }
        }
    }
}
