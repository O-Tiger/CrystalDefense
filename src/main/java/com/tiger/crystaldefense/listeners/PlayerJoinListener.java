package com.tiger.crystaldefense.listeners;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import com.tiger.crystaldefense.CrystalDefense;

public class PlayerJoinListener implements Listener {
    private final CrystalDefense plugin;

    public PlayerJoinListener(CrystalDefense plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        plugin.getPoints().set(event.getPlayer(), 0);
        plugin.getMessages().send(event.getPlayer(), "welcome");

    }
}
