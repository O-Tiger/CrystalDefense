package com.tiger.crystaldefense.listeners;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import com.tiger.crystaldefense.CrystalDefense;
import com.tiger.crystaldefense.model.Arena;

public class CrystalBreakListener implements Listener {
    private final CrystalDefense plugin;

    public CrystalBreakListener(CrystalDefense plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onCrystalBreak(BlockBreakEvent event) {
        // Procura a arena pelo mundo do bloco
        Arena arena = plugin.findArenaByWorld(event.getBlock().getWorld());
        if (arena == null)
            return;

        // Agora pega a localização do crystal
        if (event.getBlock().getLocation().equals(arena.getCrystalLoc())) {
            event.setCancelled(true);
            plugin.getMessages().send(event.getPlayer(), "cannot-break-crystal");
        }
    }

}
