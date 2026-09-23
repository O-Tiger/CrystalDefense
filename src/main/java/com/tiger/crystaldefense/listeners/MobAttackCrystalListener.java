package com.tiger.crystaldefense.listeners;

import com.tiger.crystaldefense.CrystalDefense;
import com.tiger.crystaldefense.model.Arena;

import org.bukkit.attribute.Attribute;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityExplodeEvent;

public class MobAttackCrystalListener implements Listener {
    private final CrystalDefense plugin;

    public MobAttackCrystalListener(CrystalDefense plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onEntityDamageByEntity(EntityDamageByEntityEvent e) {
        Entity victim = e.getEntity();

        if (!(victim instanceof Villager villager))
            return;

        Arena arena = plugin.findArenaByCrystalEntity(victim.getUniqueId());

        if (arena == null || !arena.isCrystalTarget(victim))
            return;

        if (e.getDamager() instanceof Player && !plugin.getCfg().allowVillagerDamageByPlayer()) {
            e.setCancelled(true);
            return;
        }

        double damage = e.getDamage();

        if (e.getDamager() instanceof Creeper) {
            damage *= plugin.getCfg().getCreeperDamageMultiplier();
        } else if (e.getDamager() instanceof Wither) {
            damage *= plugin.getCfg().getWitherDamageMultiplier();
        } else if (e.getDamager() instanceof Projectile projectile) {
            if (projectile.getShooter() instanceof Player) {
                damage *= plugin.getCfg().getArrowDamageMultiplier();
            }
        }

        if (arena.hasCrystal()) {
            arena.getCrystal().damage(damage);
        }
        if (arena.getCrystal().isDead()) {
            e.setCancelled(true);
            villager.setHealth(villager.getAttribute(Attribute.GENERIC_MAX_HEALTH).getBaseValue());
            arena.stop();
        }
    }

    @EventHandler
    public void onEntityExplode(EntityExplodeEvent e) {
        Arena arena = plugin.findArenaByWorld(e.getEntity().getWorld());
        if (arena == null || arena.getCrystalLoc() == null)
            return;

        double radius = plugin.getCfg().getCrystalProtectRadius();
        if (arena.getCrystalLoc().distanceSquared(e.getLocation()) <= radius * radius) {
            double damage = plugin.getCfg().getExplosionBaseDamage();

            if (e.getEntity() instanceof Creeper) {
                damage *= plugin.getCfg().getCreeperExplosionMultiplier();
            }

            if (arena.hasCrystal()) {
                arena.getCrystal().damage(damage);
                if (arena.getCrystal().isDead()) {
                    arena.stop();
                }
            }

            e.blockList().clear();
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onMobKill(EntityDeathEvent e) {
        if (e.getEntity().getKiller() != null) {

            Player killer = e.getEntity().getKiller();
            int gained = plugin.getCfg().getPointsPerKill();
            Arena arena = plugin.findArenaByWorld(e.getEntity().getWorld());

            plugin.getPoints().add(killer, gained);
            plugin.getMessages().sendPoints(killer, "points-gained", arena, gained);
        }
    }
}
