package com.tiger.crystaldefense.listeners;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import com.tiger.crystaldefense.CrystalDefense;

@SuppressWarnings("unused")
public class PlayerKillListener implements Listener {
    private final CrystalDefense plugin;

    public PlayerKillListener(CrystalDefense plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerKill(PlayerDeathEvent event) {
        // lógica ao jogador morrer (ex: tirar pontos, respawn, etc.)
    }
}
