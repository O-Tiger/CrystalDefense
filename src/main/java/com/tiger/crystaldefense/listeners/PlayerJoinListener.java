package com.tiger.crystaldefense.listeners;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import com.tiger.crystaldefense.CrystalDefense;
import com.tiger.crystaldefense.model.Arena;

public class PlayerJoinListener implements Listener {
    private final CrystalDefense plugin;
    private Arena arena;

    public PlayerJoinListener(CrystalDefense plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent e) {
        plugin.getMessages().send(e.getPlayer(), "welcome", arena);
        plugin.getMessages().send(e.getPlayer(), "your-points", arena);

    }
}
