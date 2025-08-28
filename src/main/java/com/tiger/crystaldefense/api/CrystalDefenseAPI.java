package com.tiger.crystaldefense.api;

import org.bukkit.entity.Player;

import com.tiger.crystaldefense.model.Arena;

public interface CrystalDefenseAPI {
    Arena getArena(String id);

    boolean startArena(String id, int wave);

    void stopArena(String id);

    int getPlayerPoints(Player player);

    void addPlayerPoints(Player player, int amount);

    int getCurrentWave(String id);

    double getCrystalHealth(String id);
}
