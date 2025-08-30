package com.tiger.crystaldefense.placeholders;

import com.tiger.crystaldefense.CrystalDefense;
import com.tiger.crystaldefense.model.Arena;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

@SuppressWarnings("deprecation")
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
                return a == null ? "NONE" : a.getMode().name();
            case "arena":
                return a == null ? "NONE" : a.getId();
            case "players_world":
                if (a == null || a.getCrystalLoc() == null)
                    return "0";
                return String.valueOf(a.getCrystalLoc().getWorld().getPlayers().size());
            case "points":
                if (player == null || player.getPlayer() == null)
                    return "0";
                return String.valueOf(plugin.getPoints().get(player.getPlayer()));
        }
        return null;
    }

    @Override
    public String onPlaceholderRequest(Player p, String params) {
        if (p == null)
            return "";

        Arena arena = plugin.getArenas().getArenaByPlayer(p);
        if (arena == null)
            return "";

        switch (params.toLowerCase()) {
            case "wave":
                return String.valueOf(arena.getCurrentWave());
            case "health":
                return String.valueOf((int) arena.getCrystalHealth());
            case "points":
                return String.valueOf(plugin.getPoints().get(p));
        }
        return null;
    }
}
