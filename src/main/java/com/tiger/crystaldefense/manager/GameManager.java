package com.tiger.crystaldefense.manager;

import com.tiger.crystaldefense.model.Arena;
import java.util.HashMap;
import java.util.Map;

public class GameManager {
    private final Map<String, Arena> arenas;

    public GameManager() {
        this.arenas = new HashMap<>();
    }

    public void createArena(String name) {
        if (!arenas.containsKey(name)) {
            arenas.put(name, new Arena(name));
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
            arena.start();
        }
    }

    public void stopGame(String arenaName) {
        Arena arena = getArena(arenaName);
        if (arena != null) {
            arena.stop();
        }
    }
}