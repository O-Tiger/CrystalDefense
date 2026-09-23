package com.tiger.crystaldefense.listeners;

import com.tiger.crystaldefense.CrystalDefense;
import com.tiger.crystaldefense.model.Arena;
import org.bukkit.entity.Monster;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityTargetEvent;

public class MobTargetListener implements Listener {
    private final CrystalDefense plugin;

    public MobTargetListener(CrystalDefense plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onTarget(EntityTargetEvent e) {
        if (!(e.getEntity() instanceof Monster monster)) return;

        Arena arena = plugin.findArenaByWorld(monster.getWorld());
        if (arena == null) return;

        // só mobs spawnados pela arena podem mirar no cristal
        if (!arena.isSpawnedEntity(monster.getUniqueId())) return;

        // garante que o alvo existe (villager do Villager)
        var target = arena.getCrystalTarget();
        if (target == null || !target.isValid()) {
            // se ainda não existe, cria via marker
            if (arena.getCrystalLoc() != null) {
                arena.getMarker().spawnVisualCrystal();
                target = arena.getCrystalTarget();
            }
        }

        // define como alvo do mob
        if (target != null && target.isValid()) {
            e.setTarget(target);
        }
    }
}
