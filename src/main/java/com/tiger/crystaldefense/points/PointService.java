package com.tiger.crystaldefense.points;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import com.tiger.crystaldefense.CrystalDefense;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class PointService {

    private final CrystalDefense plugin;
    private File file;
    private FileConfiguration data;

    private final Map<UUID, Integer> points = new ConcurrentHashMap<>();

    public PointService(CrystalDefense plugin) {
        this.plugin = plugin;
        load();
    }
    /*
     * ======================
     * Persistência
     * ======================
     */

    private void load() {
        file = new File(plugin.getDataFolder(), "points.yml");
        if (!file.exists()) {
            try {
                file.getParentFile().mkdirs();
                file.createNewFile();
            } catch (IOException e) {
                plugin.getLogger().warning("[CrystalDefense] Não foi possível criar points.yml");
            }
            plugin.saveResource("points.yml", false);
        }

        data = YamlConfiguration.loadConfiguration(file);

        for (String key : data.getKeys(false)) {
            try {
                UUID uuid = UUID.fromString(key);
                int value = data.getInt(key, 0);
                points.put(uuid, value);
            } catch (Exception ignored) {
            }
        }
    }

    public void save() {
        for (Map.Entry<UUID, Integer> entry : points.entrySet()) {
            data.set(entry.getKey().toString(), entry.getValue());
        }
        try {
            data.save(file);
        } catch (IOException e) {
            plugin.getLogger().warning("Não foi possível salvar points.yml");
            e.printStackTrace();
        }
    }

    /*
     * ======================
     * Métodos de acesso
     * ======================
     */

    public int get(Player player) {
        return points.getOrDefault(player.getUniqueId(), 0);
    }

    public void add(Player player, int amount) {
        points.put(player.getUniqueId(), amount);
        save();
    }

    /*
     * ======================
     * Utilidades
     * ======================
     */
    /*
     * public Map<UUID, Integer> all() {
     * return points;
     * }
     * 
     * public Map<UUID, Integer> forceAll() {
     * return Collections.unmodifiableMap(points);
     * }
     * 
     * public List<Map.Entry<UUID, Integer>> getTop(int limit) {
     * return points.entrySet().stream()
     * .sorted((a, b) -> Integer.compare(b.getValue(), a.getValue()))
     * .limit(Math.max(0, limit))
     * .collect(Collectors.toList());
     * }
     * 
     * public String getName(UUID id) {
     * OfflinePlayer op = Bukkit.getOfflinePlayer(id);
     * return op != null && op.getName() != null ? op.getName() : id.toString();
     * }
     */
}
