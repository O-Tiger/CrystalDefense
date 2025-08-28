package com.tiger.crystaldefense.listeners;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityTargetEvent;
import com.tiger.crystaldefense.CrystalDefense;

@SuppressWarnings("unused")
public class MobTargetListener implements Listener {
    private final CrystalDefense plugin;

    public MobTargetListener(CrystalDefense plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onMobTarget(EntityTargetEvent event) {
        // lógica pra mobs não mirarem em jogadores errados / crystal
    }
}
