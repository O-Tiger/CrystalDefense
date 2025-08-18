package com.tiger.crystaldefense.listener;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;

public class CrystalBreakListener implements Listener {

    @EventHandler
    public void onCrystalBreak(BlockBreakEvent event) {
        // Logic to handle crystal breaking
        // For example, check if the block is the crystal and handle accordingly
    }
}