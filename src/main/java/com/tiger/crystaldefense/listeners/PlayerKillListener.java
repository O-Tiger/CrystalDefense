package com.tiger.crystaldefense.listeners;

import java.util.UUID;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import com.tiger.crystaldefense.CrystalDefense;
import com.tiger.crystaldefense.model.Arena;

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

    @EventHandler
    public void onEntityDeath(EntityDeathEvent e) {
        UUID id = e.getEntity().getUniqueId();
        Arena arena = plugin.findArenaByWorld(e.getEntity().getWorld());

        if (arena != null && arena.isSpawnedEntity(id)) {
            arena.removeSpawnedEntity(id);

            Player killer = e.getEntity().getKiller();
            if (killer != null) {
                int gained = plugin.getCfg().getPointsPerKill();
                plugin.getPoints().add(killer, gained);

               
            plugin.getPoints().add(killer, gained);
            plugin.getMessages().sendPoints(killer, "points-gained", arena, gained);
            }
            // Verifica se acabou a wave
            if (arena.isRunning() && arena.getSpawnedEntities().isEmpty()) {
                int nextWave = arena.getCurrentWave() + 1;
                plugin.getWaves().spawnWave(arena, nextWave);
                arena.setCurrentWave(nextWave);

                // Avisar jogadores
                for (Player p : arena.getPlayers()) {
                    p.sendMessage("§aWave " + nextWave + " iniciada!");
                }
            }
        }
    }
}
