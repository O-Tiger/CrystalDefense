package com.tiger.crystaldefense.manager;

import com.tiger.crystaldefense.model.Arena;
import java.util.HashMap;
import java.util.Map;

public class ArenaManager {
    private final Map<String, Arena> arenas;

    public ArenaManager() {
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
}