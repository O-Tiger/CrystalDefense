package com.tiger.crystaldefense.hud;

import com.tiger.crystaldefense.CrystalDefense;
import com.tiger.crystaldefense.model.Arena;
import org.bukkit.Bukkit;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

public class HUDTask extends BukkitRunnable {
    private final CrystalDefense plugin;
    private final Arena arena;
    private final BossBar bar;

    public HUDTask(CrystalDefense plugin, Arena arena, BossBar bar) {
        this.plugin = plugin;
        this.arena = arena;
        this.bar = bar;
    }

    @Override
    public void run() {
        if (!arena.isRunning()) {
            bar.removeAll();
            cancel();
            return;
        }

        String format = plugin.getCfg().getHudFormat()
                .replace("%wave%", String.valueOf(arena.getCurrentWave()))
                .replace("%health%", String.valueOf((int) arena.getCrystalHealth()))
                .replace("%points%", String.valueOf(plugin.getPoints()));

        bar.setTitle(format);

        // Garantir que todos os players da arena tenham a bossbar
        for (Player p : arena.getPlayers()) {
            if (!bar.getPlayers().contains(p)) {
                bar.addPlayer(p);
            }
        }
    }
}
