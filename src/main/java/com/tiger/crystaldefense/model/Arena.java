package com.tiger.crystaldefense.model;

import com.tiger.crystaldefense.crystal.Crystal;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

import java.util.HashSet;
import java.util.Set;

public class Arena {
    private final String id;
    private Crystal crystal;
    private Location crystalLoc;
    private Entity crystalTarget;
    private double crystalMaxHealth;
    private double crystalHealth;
    private Location spawn;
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
        removeVisuals();
    }

    public Entity getOrCreateCrystalTarget() {
        if (crystalLoc == null)
            return null;

        if (crystalTarget == null || !crystalTarget.isValid()) {
            crystalTarget = crystalLoc.getWorld().spawn(crystalLoc, org.bukkit.entity.ArmorStand.class, stand -> {
                stand.setInvisible(true);
                stand.setInvulnerable(false);
                stand.setMarker(true);
                stand.setCustomNameVisible(true);
                stand.setGravity(false);
            });
        }
        return crystalTarget;
    }

    public Entity getCrystalTarget() {
        return crystalTarget;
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

    public boolean hasCrystal() {
        return crystal != null && !crystal.isDead();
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
        return crystalLoc;
    }

    public void setCrystal(Crystal crystal) {
        this.crystal = crystal;
    }

    public void setCrystalLoc(Location loc) {
        this.crystalLoc = loc;
    }

    public void removeVisuals() {
        if (crystalTarget != null) {
            crystalTarget.remove();
            crystalTarget = null;
        }
        if (crystal != null && crystal.getEntity() != null && !crystal.getEntity().isDead()) {
            crystal.getEntity().remove();
            crystal = null;
        }
    }

}
