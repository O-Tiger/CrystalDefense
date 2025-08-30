package com.tiger.crystaldefense.crystal;

import org.bukkit.Location;
import org.bukkit.entity.EnderCrystal;

import com.tiger.crystaldefense.CrystalDefense;
import com.tiger.crystaldefense.model.Arena;

public class Crystal {
    private Location location;
    private final EnderCrystal entity;
    private double health;
    private final CrystalDefense plugin;

    public Crystal(CrystalDefense plugin, Location location, EnderCrystal entity, double baseHealth) {
        this.plugin = plugin;
        this.location = location;
        this.entity = entity;
        this.health = baseHealth;
    }

    public static Crystal spawnCrystal(CrystalDefense plugin, Arena arena) {
        if (arena.getCrystalLoc() == null) {
            return null;
        }

        // Spawna a entidade vanilla
        Location loc = arena.getCrystalLoc();
        EnderCrystal e = loc.getWorld().spawn(loc, EnderCrystal.class);
        e.setShowingBottom(false);

        // Cria wrapper do plugin
        double baseHealth = plugin.getCfg().getCrystalBaseHealth();
        Crystal c = new Crystal(plugin, loc, e, baseHealth);

        arena.setCrystal(c);

        return c;
    }

    public Location getLocation() {
        return location;
    }

    public void setLocation(Location location) {
        this.location = location;
        if (entity != null) {
            entity.teleport(location); // mantém sincronizado
        }
    }

    public EnderCrystal getEntity() {
        return entity;
    }

    public double getHealth() {
        return health;
    }

    public void damage(double amount) {
        this.health = Math.max(0, health - amount);
        if (this.health <= 0) {
            entity.remove();
        }
    }

    public boolean isDead() {
        return health <= 0 || entity.isDead();
    }
}
