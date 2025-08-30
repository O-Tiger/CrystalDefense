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

        Location loc = arena.getCrystalLoc();
        EnderCrystal e = loc.getWorld().spawn(loc, EnderCrystal.class);
        e.setShowingBottom(false);

        Crystal c = new Crystal(plugin, loc, e, plugin.getCfg().getCrystalBaseHealth());
        arena.setCrystal(c);

        return c;
    }
}
