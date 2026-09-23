package com.tiger.crystaldefense.crystal;

import com.tiger.crystaldefense.CrystalDefense;
import com.tiger.crystaldefense.model.Arena;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Villager;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.entity.EntityType;

public class CrystalMarker {
    private final CrystalDefense plugin;
    private final Arena arena;
    private Villager villager;
    private ArmorStand displayStand;

    public CrystalMarker(CrystalDefense plugin, Arena arena) {
        this.plugin = plugin;
        this.arena = arena;
    }

    public Villager getOrCreate() {
        Location loc = arena.getCrystalLoc() != null ? arena.getCrystalLoc() : arena.getSpawn();
        if (loc == null)
            return null;

        if (villager == null || !villager.isValid()) {

            villager = (Villager) loc.getWorld().spawnEntity(loc, EntityType.VILLAGER);
            double baseHealth = plugin.getCfg().getCrystalHealth();
            villager.getAttribute(Attribute.GENERIC_MAX_HEALTH).setBaseValue(baseHealth);
            villager.setHealth(baseHealth);

            villager.setInvisible(plugin.getCfg().villagerVisible());
            villager.setInvulnerable(false);
            villager.setAI(false);
            villager.setGravity(false);
            villager.setSilent(true);

            try {
                villager.setCollidable(false);
            } catch (NoSuchMethodError ignore) {
            }
            villager.setCustomNameVisible(plugin.getCfg().villagerVisible());
            boolean particles = plugin.getCfg().crystalParticlesEnabled();

            if (!particles) {
                villager.setSilent(true);
                villager.setCustomNameVisible(false);
            }
            NamespacedKey key = new NamespacedKey(plugin, "crystal_arena");
            villager.getPersistentDataContainer().set(key, PersistentDataType.STRING, arena.getId());

            arena.setCrystalTarget(villager);
        }

        return villager;
    }

    public ArmorStand spawnVisualCrystal() {
        Location loc = arena.getCrystalLoc() != null ? arena.getCrystalLoc() : arena.getSpawn();
        if (loc == null)
            return null;

        if (displayStand != null && displayStand.isValid())
            return displayStand;

        displayStand = (ArmorStand) loc.getWorld().spawn(loc, ArmorStand.class, stand -> {
            stand.setInvisible(true);
            stand.setMarker(true);
            stand.setGravity(false);
            stand.setInvulnerable(true);

            stand.setCustomName(arena.getCrystalDisplayName());
            stand.setCustomNameVisible(true);

        });
        try {
            NamespacedKey key = new NamespacedKey(plugin, "crystal_arena");
            displayStand.getPersistentDataContainer().set(key, PersistentDataType.STRING, arena.getId());
        } catch (Exception ignored) {
        }

        return displayStand;

    }

    public void updateDisplay() {
        if (displayStand != null && displayStand.isValid()) {
            displayStand.setCustomName(arena.getCrystalDisplayName());
            displayStand.setCustomNameVisible(true);
        }
    }

    /**
     * Remove Villager e ArmorStand.
     */
    public void remove() {
        if (villager != null && villager.isValid())
            villager.remove();
        if (displayStand != null && displayStand.isValid())
            displayStand.remove();

    }

    public Villager getCrystalTarget() {
        return villager;
    }

    public ArmorStand getDisplayStand() {
        return displayStand;
    }

    public void setCrystalTarget(Villager target) {
        this.villager = target;
    }
}
