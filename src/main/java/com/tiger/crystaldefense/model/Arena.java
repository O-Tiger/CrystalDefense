package com.tiger.crystaldefense.model;

import com.tiger.crystaldefense.CrystalDefense;
import com.tiger.crystaldefense.crystal.Crystal;
import com.tiger.crystaldefense.crystal.CrystalMarker;
import com.tiger.crystaldefense.hud.HUDTask;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.entity.Villager;
import org.bukkit.inventory.ItemStack;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@SuppressWarnings("unused")
public class Arena {
    private final String id;
    private Crystal crystal;
    private Location crystalLoc, spawn;;
    private double crystalMaxHealth, crystalHealth;

    public BossBar bar;
    private int currentWave;
    private HUDTask hudTask;
    private boolean running, paused;
    private GameMode mode = GameMode.SOLO;
    private final CrystalMarker marker;
    private final CrystalDefense plugin;
    private final Set<UUID> players = ConcurrentHashMap.newKeySet();
    private final Set<UUID> spawnedEntities = ConcurrentHashMap.newKeySet();

    public Arena(CrystalDefense plugin, String id, Crystal crystal, double crystalMaxHealth) {
        this.id = id;
        this.plugin = plugin;
        this.crystal = crystal;
        this.crystalHealth = crystalMaxHealth;
        this.crystalMaxHealth = crystalMaxHealth;

        this.marker = new CrystalMarker(plugin, this);

        // inicializa BossBar ANTES de passar pro HUDTask
        this.bar = Bukkit.createBossBar("Crystal Defense", BarColor.BLUE, BarStyle.SEGMENTED_10);
        this.bar.setVisible(false);

    }

    public void tick() {
        if (hasCrystal()) {
            marker.updateDisplay();
        }
    }

    public void start(int wave) {
        this.running = true;
        this.currentWave = wave;
        this.paused = false;

        // cria alvo do cristal se não existir
        getOrCreateCrystalTarget();

        if (hudTask == null || hudTask.isCancelled()) {
            this.hudTask = new HUDTask(plugin, this, bar);
            hudTask.runTaskTimer(plugin, 0L, 20L);
        }
        getSpawnVisualCrystal();
    }

    public void stop() {
        this.running = false;
        this.paused = false;
        this.currentWave = 0;
        players.clear();
        clearSpawnedEntities();
        removeVisuals();
    }

    // MARK: WAVE CONFIGS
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

    // MARK: PLAYERS LOGIC
    public String getId() {
        return id;
    }

    public void addPlayer(Player player) {
        players.add(player.getUniqueId());
    }

    public void removePlayer(Player player) {
        players.remove(player.getUniqueId());
    }

    public Set<Player> getPlayers() {
        return players.stream()
                .map(Bukkit::getPlayer)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
    }

    // MARK: CRYSTAL CONFIGS
    public Crystal getCrystal() {
        return crystal;
    }

    public double getCrystalHealth() {
        return crystal != null ? crystal.getHealth() : crystalHealth;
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

    public void setCrystalHealth(double crystalHealth) {
        this.crystalHealth = Math.min(crystalHealth, crystalMaxHealth);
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

    public void updateCrystalName() {
        marker.updateDisplay();

    }

    public String getCrystalDisplayName() {
        int hp = (int) (crystal != null ? crystal.getHealth() : crystalHealth);
        int max = (int) (crystal != null ? crystal.getMaxHealth() : crystalMaxHealth);
        double percent = (hp * 100.0) / max;

        String color = percent > 50 ? ChatColor.GREEN.toString()
                : (percent > 20 ? ChatColor.YELLOW.toString() : ChatColor.RED.toString());
        return ChatColor.AQUA + "Cristal " + ChatColor.GRAY + "["
                + color + hp + ChatColor.WHITE + "/" + ChatColor.RED + max + "❤"
                + ChatColor.GRAY + "]";
    }

    // MARK: Target (Villager invisível)
    public Villager getCrystalTarget() {
        return marker.getCrystalTarget();
    }

    public void setCrystalTarget(Villager target) {
        marker.setCrystalTarget(target);
    }

    public Villager getOrCreateCrystalTarget() {
        return marker.getOrCreate();
    }

    public boolean isCrystalTarget(Entity entity) {
        return getCrystalTarget() != null && getCrystalTarget().getUniqueId().equals(entity.getUniqueId());

    }

    public ArmorStand getSpawnVisualCrystal() {
        return marker.spawnVisualCrystal();

    }

    public CrystalMarker getMarker() {
        return marker;
    }

    // MARK: Entity track
    public void addSpawnedEntity(UUID id) {
        if (id != null)
            spawnedEntities.add(id);
    }

    public void removeSpawnedEntity(UUID id) {
        if (id != null)
            spawnedEntities.remove(id);
    }

    public boolean isSpawnedEntity(UUID id) {
        return id != null && spawnedEntities.contains(id);
    }

    public void clearSpawnedEntities() {
        spawnedEntities.clear();
    }

    public Set<UUID> getSpawnedEntities() {
        return spawnedEntities;
    }

    public void cleanupSpawnedEntities() {
        spawnedEntities.removeIf(uuid -> {
            var entity = Bukkit.getEntity(uuid);
            return entity == null || entity.isDead();
        });
    }

    public void removeVisuals() {
        marker.remove();

        if (hudTask != null) {
            hudTask.getBar().removeAll();
            hudTask.cancel();
            hudTask = null;
        }
    }
}
