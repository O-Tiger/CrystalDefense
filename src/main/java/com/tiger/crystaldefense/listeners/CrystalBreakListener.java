package com.tiger.crystaldefense.listeners;

import com.tiger.crystaldefense.CrystalDefense;
import com.tiger.crystaldefense.model.Arena;

import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;
import org.bukkit.entity.Villager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;

public class CrystalBreakListener implements Listener {
    private final CrystalDefense plugin;

    public CrystalBreakListener(CrystalDefense plugin) {
        this.plugin = plugin;
    }

    /**
     * Bloqueia dano direto ao Villager (alvo lógico) por jogador ou efeitos
     * externos.
     * O dano real é tratado via Crystal.damage() por mobs.
     */
    @EventHandler
    public void onVillagerDamage(EntityDamageByEntityEvent e) {
        if (!(e.getEntity() instanceof Villager villager))
            return;

        Arena arena = plugin.findArenaByCrystalEntity(villager.getUniqueId());
        if (arena == null)
            return;

        if (e.getDamager() instanceof Player player) {
            if (!plugin.getCfg().allowVillagerDamageByPlayer()) {
                e.setCancelled(true);
                plugin.getMessages().send(player, "cannot-break-crystal", arena);
            }
        }
    }

    /**
     * Captura dano genérico em Villager (fogo, queda, magia, etc.)
     */
    @EventHandler
    public void onVillagerGenericDamage(EntityDamageEvent e) {
        if (!(e.getEntity() instanceof Villager villager))
            return;

        Arena arena = plugin.findArenaByCrystalEntity(villager.getUniqueId());
        if (arena == null)
            return;

        // Redireciona o dano ao sistema do cristal
        double damage = e.getDamage();
        if (arena.hasCrystal()) {
            arena.getCrystal().damage(damage);

            // Se cristal "morreu", cancela para o villager não sumir
            if (arena.getCrystal().isDead()) {
                e.setCancelled(true);
                villager.setHealth(villager.getAttribute(Attribute.GENERIC_MAX_HEALTH).getBaseValue());
                arena.stop();
            }
        }
    }
}
