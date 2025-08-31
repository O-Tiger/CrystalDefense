package com.tiger.crystaldefense.arena;

import com.tiger.crystaldefense.crystal.Crystal;
import com.tiger.crystaldefense.model.Arena;

import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.*;

public class ArenaManager {
    private final Map<String, Arena> arenas = new HashMap<>();
    private final double crystalMaxHealth;

    public ArenaManager(double crystalMaxHealth) {
        this.crystalMaxHealth = crystalMaxHealth;
    }

  public Arena createArena(String id, Location crystalLocation, double crystalMaxHealth) {
    // Se já existe, apenas retorna
    if (arenas.containsKey(id.toLowerCase())) {
        return arenas.get(id.toLowerCase());
    }

    // Cria nova arena
    Arena arena = new Arena(id, null, crystalMaxHealth);
    arena.setCrystalLoc(crystalLocation);

    arenas.put(id.toLowerCase(), arena);
    return arena;
}


    public Arena getArena(String id) {
        if (id == null)
            return null;
        return arenas.get(id.toLowerCase());
    }

    public Arena getArenaByPlayer(Player player) {
        for (Arena arena : arenas.values()) {
            if (arena.getPlayers().contains(player)) {
                return arena;
            }
        }
        return null;
    }

    public Collection<Arena> all() {
        return arenas.values();
    }

    public void joinArena(Player player, String id) {
        Arena arena = getArena(id);
        if (arena != null)
            arena.addPlayer(player);
    }

    public void leaveArena(Player player) {
        arenas.values().forEach(a -> a.removePlayer(player));
    }

    public boolean removeArena(String id) {
        return arenas.remove(id) != null;
    }

    public void tick() {
        for (Arena a : arenas.values()) {
            a.tick();
        }
    }
}
