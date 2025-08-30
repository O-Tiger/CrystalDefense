package com.tiger.crystaldefense.listeners;

import com.tiger.crystaldefense.CrystalDefense;
import com.tiger.crystaldefense.model.Arena;
import com.tiger.crystaldefense.model.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

@SuppressWarnings("unused")
public class PvPListener implements Listener {
    private final CrystalDefense plugin;

    public PvPListener(CrystalDefense plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onDamage(EntityDamageByEntityEvent e) {
        if (e.getEntity() instanceof Player && e.getDamager() instanceof Player) {
            if (!plugin.getCfg().getDefaultMode().equalsIgnoreCase("pvp")) {
                e.setCancelled(true);
            }
        }
    }
}
