package com.tiger.crystaldefense.utils;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.List;

@SuppressWarnings("deprecation")
public class MessageUtil {
    private final FileConfiguration config;
    private final String prefix;

    public MessageUtil(FileConfiguration config) {
        this.config = config;
        this.prefix = ChatColor.translateAlternateColorCodes('&', config.getString("prefix", "&7[Crystal] "));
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

    /**
     * Obtém mensagem única (string).
     */
    public String get(String path, String... placeholders) {
        String raw = config.getString("messages." + path, "&cMensagem não encontrada: " + path);
        raw = applyPlaceholders(raw, placeholders);
        return colorize(raw);
    }

    /**
     * Envia mensagem única.
     */
    public void send(CommandSender sender, String path, String... placeholders) {
        if (config.isList("messages." + path)) {
            sendList(sender, path, placeholders);
            return;
        }
        sender.sendMessage(get(path, placeholders));
    }

    /**
     * Envia mensagens multilinhas.
     */
    public void sendList(CommandSender sender, String path, String... placeholders) {
        List<String> lines = config.getStringList("messages." + path);
        if (lines.isEmpty()) {
            sender.sendMessage(colorize("&cMensagem não encontrada: " + path));
            return;
        }
        for (String line : lines) {
            line = applyPlaceholders(line, placeholders);
            sender.sendMessage(colorize(line));
        }
    }

    public void broadcast(String path, String... placeholders) {
    String msg = get(path);
    for (int i = 0; i < placeholders.length; i += 2) {
        msg = msg.replace(placeholders[i], placeholders[i + 1]);
    }
    Bukkit.broadcastMessage(msg);
}

}
