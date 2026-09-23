package com.tiger.crystaldefense.utils;

import com.tiger.crystaldefense.CrystalDefense;

import org.bukkit.ChatColor;
import org.bukkit.configuration.file.FileConfiguration;

@SuppressWarnings("unused")
public class ConfigUtil {

    private final CrystalDefense plugin;
    private final FileConfiguration config;

    public ConfigUtil(CrystalDefense plugin) {
        this.plugin = plugin;
        this.config = plugin.getConfig();
    }

    public int getCrystalBaseHealth() {
        return config.getInt("crystal.base-health", 1000);
    }

    public int getPointsPerKill() {
        return config.getInt("points.per-kill", 10);
    }

    public boolean isRewardMoneyEnabled() {
        return config.getBoolean("settings.reward-money", true);
    }

    public boolean isRewardExpEnabled() {
        return config.getBoolean("settings.reward-exp", true);
    }

    public boolean isHudEnabled() {
        return config.getBoolean("hud.enabled", true);
    }

    public String getHudFormat() {
        return config.getString("hud.format", "&bCristal: &c%health% ❤ &7| &aWave: %wave% &7| &6Pontos: %points%");
    }

    public int getHudUpdateInterval() {
        return config.getInt("hud.update-interval", 20);
    }

    public String getDefaultMode() {
        return config.getString("default-mode", "coop");
    }

    public int getTickInterval() {
        return config.getInt("tick-interval", 20);
    }

    public double getCrystalHealth() {
        return config.getDouble("crystal.base-health", 1000.0);
    }

    public int getMaxPlayers() {
        return config.getInt("max-players", 10);
    }

    public String getArenaName() {
        return config.getString("arena-name", "DefaultArena");
    }

    public boolean allowCrystalDamageByPlayer() {
        return config.getBoolean("settings.allow-crystal-damage", false);
    }

    public boolean allowVillagerDamageByPlayer() {
        return config.getBoolean("settings.allow-villager-target", false);
    }

    public double getCrystalProtectRadius() {
        return config.getDouble("crystal.protect-radius", 5.0);
    }

    public double getExplosionBaseDamage() {
        return config.getDouble("crystal.explosion-base-damage", 20.0);
    }

    public double getCreeperExplosionMultiplier() {
        return config.getDouble("crystal.creeper-explosion-multiplier", 2.0);
    }

    public double getArrowDamageMultiplier() {
        return config.getDouble("crystal.arrow-damage-multiplier", 1.5);
    }

    public double getCreeperDamageMultiplier() {
        return config.getDouble("crystal.creeper-damage-multiplier", 1.2);
    }

    public double getWitherDamageMultiplier() {
        return config.getDouble("crystal.wither-damage-multiplier", 2.5);
    }

    public Boolean villagerVisible() {
        return config.getBoolean("crystal.villager-visible", false);

    }

    public boolean crystalParticlesEnabled() {
        return config.getBoolean("crystal.particles", false);
    }

    public boolean crystalInvulnerable() {
        return config.getBoolean("crystal.invulnerable", false);
    }

    public String getPrefixPlugin() {
        return ChatColor.translateAlternateColorCodes('&', config.getString("prefix", "&8[&bCrystalDefense&8] "));
    }

}
