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
    public void onPvP(EntityDamageByEntityEvent e) {
        if (!(e.getEntity() instanceof Player victim))
            return;
        if (!(e.getDamager() instanceof Player damager))
            return;

        Arena a = plugin.findArenaByWorld(victim.getWorld());
        if (a == null)
            return;

        boolean configAllows = plugin.getConfig().getBoolean("gameplay.allow_pvp_damage", false);
        if (a.getMode() == GameMode.PVP && configAllows)
            return;

        e.setCancelled(true);
    }
}
