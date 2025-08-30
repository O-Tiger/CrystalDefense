package com.tiger.crystaldefense.listeners;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import com.tiger.crystaldefense.CrystalDefense;


public class PlayerKillListener implements Listener {
    private final CrystalDefense plugin;

    public PlayerKillListener(CrystalDefense plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerKill(PlayerDeathEvent event) {
        if (event.getEntity().getKiller() instanceof Player killer) {
            int points = plugin.getCfg().getPointsPerKill();
            plugin.getPoints().add(killer, points);
            killer.sendMessage("§6+ " + points + " pontos");
        }
    }
}
