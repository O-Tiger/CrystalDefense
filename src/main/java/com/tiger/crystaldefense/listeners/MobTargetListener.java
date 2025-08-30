package com.tiger.crystaldefense.listeners;

import org.bukkit.entity.Monster;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityTargetEvent;
import com.tiger.crystaldefense.CrystalDefense;
import com.tiger.crystaldefense.model.Arena;

@SuppressWarnings("unused")
public class MobTargetListener implements Listener {
    private final CrystalDefense plugin;

    public MobTargetListener(CrystalDefense plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onTarget(EntityTargetEvent e) {
        if (!(e.getEntity() instanceof Monster))
            return;

        Arena arena = plugin.findArenaByWorld(e.getEntity().getWorld());
        if (arena == null)
            return;

        var crystal = arena.getOrCreateCrystalTarget();
        if (crystal != null) {
            e.setTarget(crystal);
        }
    }

}
