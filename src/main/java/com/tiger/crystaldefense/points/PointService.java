package com.tiger.crystaldefense.points;

import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;


public class PointService {
    private final Map<Player, Integer> points = new HashMap<>();

    public int get(Player player) {
        return points.getOrDefault(player, 0);
    }

    public void add(Player player, int amount) {
        points.put(player, get(player) + amount);
    }

    public void set(Player player, int amount) {
        points.put(player, amount);
    }

    public void clear(Player player) {
        points.remove(player);
    }

    public Map<Player, Integer> all() {
        return points;
    }
}
