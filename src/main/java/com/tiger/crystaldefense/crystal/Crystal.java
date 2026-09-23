package com.tiger.crystaldefense.crystal;

import com.tiger.crystaldefense.CrystalDefense;
import com.tiger.crystaldefense.model.Arena;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Villager;
import org.bukkit.persistence.PersistentDataType;

@SuppressWarnings("unused")
public class Crystal {
    private final CrystalDefense plugin;
    private final Arena arena;
    private final ArmorStand displayStand;
    private final double maxHealth;
    private double health;
    private LivingEntity entity;

    public Crystal(CrystalDefense plugin, Arena arena, double baseHealth, ArmorStand displayStand) {
        this.plugin = plugin;
        this.arena = arena;
        this.health = baseHealth;
        this.maxHealth = baseHealth;
        this.displayStand = displayStand;
    }

    public static Crystal spawnCrystal(CrystalDefense plugin, Arena arena) {
        if (arena.getCrystalLoc() == null)
            return null;

        ArmorStand stand = arena.getMarker().spawnVisualCrystal();
        arena.getMarker().getOrCreate();
        Villager v = arena.getMarker().getOrCreate();

        double baseHealth = plugin.getCfg().getCrystalBaseHealth();
        Crystal crystal = new Crystal(plugin, arena, baseHealth, stand);

        if (v != null) {
            crystal.setEntity(v);
            // make sure arena knows the target
            arena.setCrystalTarget(v);
        }
        arena.setCrystal(crystal);
        arena.setCrystalMaxHealth(baseHealth);
        arena.setCrystalHealth(baseHealth);

        arena.updateCrystalName();

        return crystal;
    }

    public double getHealth() {
        return health;
    }

    public double getMaxHealth() {
        return maxHealth;
    }

    public boolean isDead() {
        return this.health <= 0;
    }

    public void damage(double amount) {
        if (amount <= 0)
            return;

        this.health = Math.max(0.0, this.health - amount);

        syncEntityHealth();
        updateDisplay();
        arena.updateCrystalName();

        if (isDead()) {
            if (arena.getMarker() != null) {
                arena.getMarker().remove();
            }
            arena.stop();
        }
    }

    public void heal(double amount) {
        if (amount <= 0)
            return;

        this.health = Math.min(this.maxHealth, this.health + amount);
        syncEntityHealth();
        updateDisplay();
        arena.updateCrystalName();
    }

    public void syncEntityHealth() {
        if (this.entity == null)
            return;
        try {
            double desiredMax = Math.max(1.0, this.maxHealth);
            if (entity.getAttribute(Attribute.GENERIC_MAX_HEALTH) != null) {
                entity.getAttribute(Attribute.GENERIC_MAX_HEALTH).setBaseValue(desiredMax);
            }

            double displayedHealth = Math.max(1.0, Math.min(desiredMax, this.health));

            try {
                entity.setHealth(displayedHealth);
            } catch (IllegalArgumentException | IllegalStateException ex) {
                double safe = Math.max(1.0, Math.min(entity.getMaxHealth(), displayedHealth));
                try {
                    entity.setHealth(safe);
                } catch (Exception ignored) {
                }
            }
        } catch (Exception ex) {
            // logs só para debug (se quiser)
            plugin.getLogger().fine("syncEntityHealth failed: " + ex.getMessage());
        }
    }

    public void updateDisplay() {
        if (displayStand != null && displayStand.isValid()) {
            displayStand.setCustomName(arena.getCrystalDisplayName());
            displayStand.setCustomNameVisible(true);
        }
    }

    public void remove() {
        try {
            if (entity != null && entity.isValid())
                entity.remove();
        } catch (Exception ignored) {
        }
        try {
            if (displayStand != null && displayStand.isValid())
                displayStand.remove();
        } catch (Exception ignored) {
        }
    }

    public ArmorStand getDisplayStand() {
        return displayStand;
    }

    public LivingEntity getEntity() {
        return this.entity;
    }

    public void setEntity(LivingEntity ent) {
        this.entity = ent;
        try {
            NamespacedKey key = new NamespacedKey(plugin, "crystal_arena");
            ent.getPersistentDataContainer().set(key, PersistentDataType.STRING, arena.getId());
        } catch (Exception ignored) {
        }
      
        syncEntityHealth();
    }

}