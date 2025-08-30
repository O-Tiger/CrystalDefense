package com.tiger.crystaldefense.utils;

import org.bukkit.configuration.file.FileConfiguration;

import com.tiger.crystaldefense.CrystalDefense;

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

    public int getCrystalHealth() {
        return config.getInt("crystal-health", 100);
    }

    public int getMaxPlayers() {
        return config.getInt("max-players", 10);
    }

    public String getArenaName() {
        return config.getString("arena-name", "DefaultArena");
    }

    public boolean allowCrystalDamageByPlayer() {
        return config.getBoolean("settings.allow-crystal-damage-by-player", false);
    }

}
