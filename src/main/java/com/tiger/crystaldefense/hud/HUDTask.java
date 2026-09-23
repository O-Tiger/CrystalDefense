package com.tiger.crystaldefense.hud;

import com.tiger.crystaldefense.CrystalDefense;
import com.tiger.crystaldefense.model.Arena;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.ArrayList;
import java.util.List;

@SuppressWarnings("unused")
public class HUDTask extends BukkitRunnable {
    private final CrystalDefense plugin;
    private final Arena arena;
    public final BossBar bar;

    public HUDTask(CrystalDefense plugin, Arena arena, BossBar bar) {
        this.plugin = plugin;
        this.arena = arena;
        this.bar = bar;
        this.bar.setVisible(false);

    }

    @Override
    public void run() {
        if (arena == null || !arena.isRunning()) {
            bar.setVisible(false);
            bar.removeAll();
            for (Player p : new ArrayList<>(bar.getPlayers())) {
                bar.removePlayer(p);
            }
            return;
        }
        bar.setVisible(true);
        bar.setTitle(arena.getCrystalDisplayName());

        double current = arena.getCrystalHealth();
        double max = Math.max(1.0, arena.getCrystalMaxHealth());
        double progress = Math.max(0.0, Math.min(1.0, current / max));
        
        
        bar.setProgress(progress);
        bar.setProgress(Math.max(0.0, Math.min(1.0, progress)));

        for (Player p : arena.getPlayers()) {
            if (!bar.getPlayers().contains(p)) {
                bar.addPlayer(p);
            }
        }
        List<Player> remove = new ArrayList<>();
        for (Player p : bar.getPlayers()) {
            if (!arena.getPlayers().contains(p))
                remove.add(p);
        }

        for (Player p : remove)
            bar.removePlayer(p);
    }

    public void addPlayer(Player p) {
        bar.addPlayer(p);
    }

    public void removeAll() {
        bar.removeAll();
    }

    public BossBar getBar() {
        return bar;
    }
}
