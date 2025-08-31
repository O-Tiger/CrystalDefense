package com.tiger.crystaldefense.listeners;

import java.util.Map;

import org.bukkit.entity.LivingEntity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

import com.tiger.crystaldefense.CrystalDefense;
import com.tiger.crystaldefense.model.Arena;

public class MobAttackCrystalListener implements Listener {
    private final CrystalDefense plugin;

    public MobAttackCrystalListener(CrystalDefense plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onMobAttackCrystal(EntityDamageByEntityEvent e) {
        Arena arena = plugin.findArenaByCrystalEntity(e.getEntity().getUniqueId());
        if (arena == null)
            return;

        if (arena.getCrystalTarget() != null &&
                arena.getCrystalTarget().getUniqueId().equals(e.getEntity().getUniqueId())) {

            e.setCancelled(true);
            double dmg = (e.getDamager().getLocation().getY() > e.getEntity().getLocation().getY() + 1.1) ? 5 : 1;
            arena.damageCrystal(dmg);

            plugin.getMessages().broadcast(arena, "crystal-damage",
                    Map.of("%health%", String.valueOf((int) arena.getCrystal().getHealth())));
        }
    }
}
