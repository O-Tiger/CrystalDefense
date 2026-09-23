package com.tiger.crystaldefense.utils;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

import com.tiger.crystaldefense.CrystalDefense;
import com.tiger.crystaldefense.model.Arena;

import java.util.List;
import java.util.Map;

public class MessageUtil {
    private final FileConfiguration messageConfig;
    private final String prefix;
    private final boolean papiEnabled;
    private final CrystalDefense plugin;

    public MessageUtil(CrystalDefense plugin, FileConfiguration messageConfig) {
        this.plugin = plugin;
        this.messageConfig = messageConfig;
        this.prefix = ChatColor.translateAlternateColorCodes('&',
                messageConfig.getString("prefix", "&7[Crystal] "));
        this.papiEnabled = Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI");
    }

    private String applyPlaceholders(String msg, String... placeholders) {
        for (int i = 0; i + 1 < placeholders.length; i += 2) {
            msg = msg.replace(placeholders[i], placeholders[i + 1]);
        }
        return msg;
    }

    private String colorize(String msg) {
        return ChatColor.translateAlternateColorCodes('&', prefix + msg);
    }

    private String applyPAPI(CommandSender sender, String msg) {
        if (papiEnabled && sender instanceof Player) {
            try {
                return me.clip.placeholderapi.PlaceholderAPI.setPlaceholders((Player) sender, msg);
            } catch (Throwable ignored) {
                // caso dê erro, retorna msg normal
            }
        }
        return msg;
    }

    /**
     * Obtém mensagem única (string).
     */
    public String get(String path, String... placeholders) {
        path = clean(path);
        String raw = messageConfig.getString("messages." + path, "&cMensagem não encontrada: " + path);
        raw = applyPlaceholders(raw, placeholders);
        return colorize(raw);
    }

    public String get(String key, Map<String, String> replacements) {
        key = clean(key);
        String raw = messageConfig.getString("messages." + key, key);

        if (replacements != null) {
            for (Map.Entry<String, String> entry : replacements.entrySet()) {
                raw = raw.replace("%" + entry.getKey() + "%", entry.getValue());
            }
        }

        return ChatColor.translateAlternateColorCodes('&', raw);
    }

    /**
     * Envia mensagem única.
     */
    public void send(CommandSender sender, String path, Arena arena, String... placeholders) {
        path = clean(path);
        if (messageConfig.isList("messages." + path)) {
            sendList(sender, path, arena, placeholders);
            return;
        }
        String msg = get(path, placeholders);
        msg = applyNativePlaceholders(null, msg, arena);
        msg = applyPAPI(sender, msg);
        sender.sendMessage(msg);
    }

    /**
     * Envia mensagens multilinhas.
     */
    public void sendList(CommandSender sender, String path, Arena arena, String... placeholders) {
        path = clean(path);
        List<String> lines = messageConfig.getStringList("messages." + path);
        if (lines.isEmpty()) {
            sender.sendMessage(colorize("&cMensagem não encontrada: " + path));
            return;
        }
        for (String line : lines) {
            line = applyPlaceholders(line, placeholders);
            line = applyNativePlaceholders(null, line, arena);
            line = applyPAPI(sender, colorize(line));
            sender.sendMessage(line);
        }
    }

    public void sendCrystalMessage(CommandSender sender, Arena arena, String path) {
        String raw = messageConfig.getString("messages." + path, "&cMensagem não encontrada: " + path);

        if (arena != null && arena.getCrystalLoc() != null) {
            raw = raw.replace("%crystal_x%", String.valueOf((int) arena.getCrystalLoc().getX()));
            raw = raw.replace("%crystal_y%", String.valueOf((int) arena.getCrystalLoc().getY()));
            raw = raw.replace("%crystal_z%", String.valueOf((int) arena.getCrystalLoc().getZ()));
            raw = raw.replace("%crystal_world%", arena.getCrystalLoc().getWorld().getName());
        }

        raw = colorize(raw);
        sender.sendMessage(raw);
    }

    public void broadcast(String path, String... placeholders) {
        path = clean(path);
        String msg = get(path, placeholders);
        for (Player p : Bukkit.getOnlinePlayers()) {
            p.sendMessage(applyPAPI(p, msg));
        }
    }

    public void broadcast(Arena arena, String key, Map<String, String> replacements) {
        key = clean(key);
        String msg = get(key, replacements);
        for (Player p : arena.getPlayers()) {
            p.sendMessage(applyPAPI(p, msg));
        }
    }

    private String clean(String key) {
        return key == null ? "" : key.trim();
    }

    private String applyNativePlaceholders(Player player, String msg, Arena arena) {
        if (arena != null) {
            if (arena.getCrystalLoc() != null) {

                msg = msg.replace("%crystal_x%", String.valueOf((int) arena.getCrystalLoc().getX()));
                msg = msg.replace("%crystal_y%", String.valueOf((int) arena.getCrystalLoc().getY()));
                msg = msg.replace("%crystal_z%", String.valueOf((int) arena.getCrystalLoc().getZ()));
                msg = msg.replace("%crystal_world%", arena.getCrystalLoc().getWorld().getName());
            }
            if (arena.getSpawn() != null) {
                msg = msg.replace("%mobs_x%", String.valueOf((int) arena.getSpawn().getX()));
                msg = msg.replace("%mobs_y%", String.valueOf((int) arena.getSpawn().getY()));
                msg = msg.replace("%mobs_z%", String.valueOf((int) arena.getSpawn().getZ()));
                msg = msg.replace("%mobs_world%", arena.getSpawn().getWorld().getName());
            }
            msg = msg.replace("%arena%", arena.getId());
            msg = msg.replace("%mode%", arena.getMode().name());
            msg = msg.replace("%wave%", String.valueOf(arena.getCurrentWave()));

        }
        return msg;
    }

    public void sendPoints(Player player, String msg, Arena arena, int gained) {

        if (msg == null)
            return;

        msg = ChatColor.translateAlternateColorCodes('&', msg);

        msg = msg.replace("%points_gained%", String.valueOf(gained));
        msg = msg.replace("%points_total%", String.valueOf(plugin.getPoints().get(player)));
        msg = msg.replace("%player_name%", player.getName());

        if (arena != null) {
            msg = msg.replace("%arena%", arena.getId());
        }

        player.sendMessage(prefix + msg);
    }
}
