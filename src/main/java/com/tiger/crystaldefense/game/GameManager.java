package com.tiger.crystaldefense.game;

import com.tiger.crystaldefense.CrystalDefense;
import com.tiger.crystaldefense.crystal.Crystal;
import com.tiger.crystaldefense.model.Arena;
import org.bukkit.Location;

import java.util.HashMap;
import java.util.Map;

public class GameManager {
    private final Map<String, Arena> arenas;
    private final CrystalDefense plugin;

    public GameManager(CrystalDefense plugin) {
        this.plugin = plugin;
        this.arenas = new HashMap<>();
    }

    public void createArena(String id, Location crystalLocation, double crystalMaxHealth) {
        if (!arenas.containsKey(id)) {
            Arena arena = new Arena(plugin, id, null, crystalMaxHealth);
            arena.setCrystalLoc(crystalLocation);

            Crystal crystal = Crystal.spawnCrystal(plugin, arena);
            arena.setCrystal(crystal);

            arenas.put(id, arena);
        }
    }

    public void removeArena(String name) {
        arenas.remove(name);
    }

    public Arena getArena(String name) {
        return arenas.get(name);
    }

    public Map<String, Arena> getArenas() {
        return arenas;
    }

    public void startGame(String arenaName) {
        Arena arena = getArena(arenaName);
        if (arena != null) {
            arena.start(1);
        }
    }

    public void stopGame(String arenaName) {
        Arena arena = getArena(arenaName);
        if (arena != null) {
            arena.stop();
        }
    }
}