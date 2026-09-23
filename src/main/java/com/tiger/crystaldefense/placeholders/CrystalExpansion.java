package com.tiger.crystaldefense.placeholders;

import com.tiger.crystaldefense.CrystalDefense;

import com.tiger.crystaldefense.model.Arena;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;

import org.bukkit.OfflinePlayer;

import org.bukkit.entity.Player;

import org.jetbrains.annotations.NotNull;

public class CrystalExpansion extends PlaceholderExpansion {
    private final CrystalDefense plugin;

    public CrystalExpansion(CrystalDefense plugin) {
        this.plugin = plugin;
    }

    @Override
    public @NotNull String getIdentifier() {
        return "crystal"; // %crystal_wave%, %crystal_health%, etc
    }

    @Override
    public @NotNull String getAuthor() {
        return "Tiger";
    }

    @Override
    public @NotNull String getVersion() {
        return plugin.getDescription().getVersion();
    }

    @Override
    public boolean persist() {
        return true;
    }

    @Override
    public String onRequest(OfflinePlayer player, @NotNull String params) {
        String key = params.toLowerCase();
        Arena a = plugin.getAnyRunningArena();

        switch (key) {
            case "wave":
                return a == null ? "0" : String.valueOf(a.getCurrentWave());
            case "crystal_health":
                return a == null ? "0" : String.valueOf((int) a.getCrystalHealth());
            case "crystal_health_max":
                return a == null ? "0" : String.valueOf((int) a.getCrystalMaxHealth());
            case "mode":
                return a == null ? "NONE" : String.valueOf(a.getMode().name());
            case "arena":
                return a == null ? "NONE" : String.valueOf(a.getId());
            case "players_world":
                if (a == null || a.getCrystalLoc() == null)
                    return "0";
                return String.valueOf(a.getCrystalLoc().getWorld().getPlayers().size());
            case "points":
                if (player == null || player.getPlayer() == null)
                    return "0";
                return String.valueOf(plugin.getPoints().get(player.getPlayer()));
            case "crystal_x":
                return a == null || a.getCrystalLoc() == null ? "0" : String.valueOf((int) a.getCrystalLoc().getX());
            case "crystal_y":
                return a == null || a.getCrystalLoc() == null ? "0" : String.valueOf((int) a.getCrystalLoc().getY());
            case "crystal_z":
                return a == null || a.getCrystalLoc() == null ? "0" : String.valueOf((int) a.getCrystalLoc().getZ());
            case "crystal_world":
                return a == null || a.getCrystalLoc() == null ? "NONE" : a.getCrystalLoc().getWorld().getName();
            case "crystal_yaw":
                return a == null || a.getCrystalLoc() == null ? "0" : String.valueOf((int) a.getCrystalLoc().getYaw());
            case "crystal_pitch":
                return a == null || a.getCrystalLoc() == null ? "0"
                        : String.valueOf((int) a.getCrystalLoc().getPitch());
            case "mobs_x":
                return a == null || a.getSpawn() == null ? "0" : String.valueOf((int) a.getSpawn().getX());
            case "mobs_y":
                return a == null || a.getSpawn() == null ? "0" : String.valueOf((int) a.getSpawn().getY());
            case "mobs_z":
                return a == null || a.getSpawn() == null ? "0" : String.valueOf((int) a.getSpawn().getZ());
            case "mobs_world":
                return a == null || a.getSpawn() == null ? "NONE" : a.getSpawn().getWorld().getName();
            case "mobs_yaw":
                return a == null || a.getSpawn() == null ? "0" : String.valueOf((int) a.getSpawn().getYaw());
            case "mobs_pitch":
                return a == null || a.getSpawn() == null ? "0"
                        : String.valueOf((int) a.getSpawn().getPitch());

        }
       /*  if (key.startsWith("top_")) {
            String[] parts = key.split("_");
            if (parts.length >= 2) {
                try {
                    int pos = Integer.parseInt(parts[1]);
                    var top = plugin.getPoints().getTop(pos);

                    if (top.size() < pos)
                        return "NONE";

                    var entry = top.get(pos - 1);

                    if (parts.length == 3 && parts[2].equals("points")) {
                        return String.valueOf(entry.getValue());
                    } else {
                        return plugin.getPoints().getName(entry.getKey());
                    }
                } catch (NumberFormatException ignored) {
                }

            }

            return null;
        } */
        return null;
    }

    @Override
    public String onPlaceholderRequest(Player p, String params) {
        if (p == null)
            return "";

        Arena a = plugin.getArenas().getArenaByPlayer(p);
        if (a == null)
            return "";

        switch (params.toLowerCase()) {
            case "wave":
                return String.valueOf(a.getCurrentWave());
            case "health":
                return String.valueOf((int) a.getCrystalHealth());
            case "points":
                return String.valueOf(plugin.getPoints().get(p));
            case "crystal_x":
                return a == null || a.getCrystalLoc() == null ? "0" : String.valueOf((int) a.getCrystalLoc().getX());
            case "crystal_y":
                return a == null || a.getCrystalLoc() == null ? "0" : String.valueOf((int) a.getCrystalLoc().getY());
            case "crystal_z":
                return a == null || a.getCrystalLoc() == null ? "0" : String.valueOf((int) a.getCrystalLoc().getZ());
            case "crystal_world":
                return a == null || a.getCrystalLoc() == null ? "NONE" : a.getCrystalLoc().getWorld().getName();
            case "crystal_yaw":
                return a == null || a.getCrystalLoc() == null ? "0" : String.valueOf((int) a.getCrystalLoc().getYaw());
            case "crystal_pitch":
                return a == null || a.getCrystalLoc() == null ? "0"
                        : String.valueOf((int) a.getCrystalLoc().getPitch());
            case "mobs_x":
                return a == null || a.getSpawn() == null ? "0" : String.valueOf((int) a.getSpawn().getX());
            case "mobs_y":
                return a == null || a.getSpawn() == null ? "0" : String.valueOf((int) a.getSpawn().getY());
            case "mobs_z":
                return a == null || a.getSpawn() == null ? "0" : String.valueOf((int) a.getSpawn().getZ());
            case "mobs_world":
                return a == null || a.getSpawn() == null ? "NONE" : a.getSpawn().getWorld().getName();
            case "mobs_yaw":
                return a == null || a.getSpawn() == null ? "0" : String.valueOf((int) a.getSpawn().getYaw());
            case "mobs_pitch":
                return a == null || a.getSpawn() == null ? "0"
                        : String.valueOf((int) a.getSpawn().getPitch());

        }
        /* if (params.toLowerCase().startsWith("top_")) {
            return onRequest(p, params);

        } */
       /*  if (params.equalsIgnoreCase("top_3")) {
            var top = plugin.getPoints().getTop(3);
            if (top.size() >= 3) {
                return plugin.getPoints().getName(top.get(2).getKey()); // nome do 3º
            }
            return "NONE";
        } */

        /* if (params.equalsIgnoreCase("top_3_points")) {
            var top = plugin.getPoints().getTop(3);
            if (top.size() >= 3) {
                return String.valueOf(top.get(2).getValue()); // pontos do 3º
            }
            return "0";
        } */
        return null;

    }

    /*
     * private String getTopName(int position) {
     * var list = plugin.getPoints().getTop(position);
     * if (list.size() < position)
     * return "Ninguém";
     * 
     * var entry = list.get(position - 1);
     * return plugin.getPoints().getName(entry.getKey());
     * }
     */
}
