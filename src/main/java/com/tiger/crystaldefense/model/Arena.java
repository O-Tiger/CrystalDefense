package com.tiger.crystaldefense.model;

import com.tiger.crystaldefense.crystal.Crystal;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.Location;
import java.util.HashSet;
import java.util.Set;

public class Arena {
    private final String id;
    private Crystal crystal;
    private Location crystalLoc;

    private double crystalMaxHealth;
    private double crystalHealth;
    private Location spawn;
    private Entity crystalEntity;
    private Entity crystalVisual;
    private final Set<Player> players = new HashSet<>();

    private boolean running;
    private boolean paused;
    private int currentWave;

    private GameMode mode = GameMode.SOLO;

    public Arena(String id, Crystal crystal, double crystalMaxHealth) {
        this.id = id;
        this.crystal = crystal;
        this.crystalMaxHealth = crystalMaxHealth;
        this.crystalHealth = crystalMaxHealth;
    }

    public Entity getOrCreateCrystalVisual() {
        if (crystalVisual == null || !crystalVisual.isValid()) {
            crystalVisual = crystalLoc.getWorld().spawn(crystalLoc, org.bukkit.entity.ArmorStand.class, stand -> {
                stand.setInvisible(true);
                stand.setInvulnerable(true);
                stand.setMarker(true);
                stand.getEquipment().setHelmet(new org.bukkit.inventory.ItemStack(org.bukkit.Material.END_CRYSTAL));
            });
        }
        return crystalVisual;
    }

    public Entity getOrCreateCrystalTarget() {
        if (crystalEntity == null || !crystalEntity.isValid()) {
            crystalEntity = crystalLoc.getWorld().spawn(crystalLoc, org.bukkit.entity.EnderCrystal.class, e -> {
                e.setInvulnerable(true);
            });
        }
        return crystalEntity;
    }

    public void damageCrystal(double amount) {
        if (crystal != null) {
            crystal.damage(amount);
            this.crystalHealth = crystal.getHealth();
        } else {
            setCrystalHealth(getCrystalHealth() - amount);
        }
        if (getCrystalHealth() <= 0) {
            stop();
        }
    }

    public void removeVisuals() {
        if (crystalEntity != null) {
            crystalEntity.remove();
            crystalEntity = null;
        }
        if (crystalVisual != null) {
            crystalVisual.remove();
            crystalVisual = null;
        }
    }

    public void tick() {

    }

    public void start(int wave) {
        this.running = true;
        this.currentWave = wave;
        this.paused = false;
    }

    public void stop() {
        this.running = false;
        this.paused = false;
        this.currentWave = 0;
        players.clear();
    }

    public boolean isRunning() {
        return running;
    }

    public boolean isPaused() {
        return paused;
    }

    public void setPaused(boolean paused) {
        this.paused = paused;
    }

    public int getCurrentWave() {
        return currentWave;
    }

    public void setCurrentWave(int currentWave) {
        this.currentWave = currentWave;
    }

    public GameMode getMode() {
        return mode;
    }

    public void setMode(GameMode mode) {
        this.mode = mode;
    }

    public Location getSpawn() {
        return spawn;
    }

    public void setSpawn(Location spawn) {
        this.spawn = spawn;
    }

    public String getId() {
        return id;
    }

    public Crystal getCrystal() {
        return crystal;
    }

    public double getCrystalMaxHealth() {
        return crystalMaxHealth;
    }

    public void setCrystalMaxHealth(double crystalMaxHealth) {
        this.crystalMaxHealth = crystalMaxHealth;
    }

    public double getCrystalHealth() {
        return crystalHealth;
    }

    public void setCrystalHealth(double crystalHealth) {
        this.crystalHealth = Math.min(crystalHealth, crystalMaxHealth);
    }

    public void addPlayer(Player player) {
        players.add(player);
    }

    public void removePlayer(Player player) {
        players.remove(player);
    }

    public Set<Player> getPlayers() {
        return players;
    }

    public Location getCrystalLoc() {
        return crystalLoc; // supondo que você tenha salvo a localização do cristal
    }

    public void setCrystal(Crystal crystal) {
        this.crystal = crystal;
        if (crystal != null) {
            this.crystalHealth = crystal.getHealth();
        }
    }

    public void setCrystalLoc(Location loc) {
        this.crystalLoc = loc; // salva posição
    }

}
