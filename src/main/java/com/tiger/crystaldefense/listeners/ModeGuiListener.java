package com.tiger.crystaldefense.listeners;

import com.tiger.crystaldefense.CrystalDefense;
import com.tiger.crystaldefense.gui.ModeSelectionGUI;
import com.tiger.crystaldefense.model.GameMode;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;

@SuppressWarnings("deprecation")
public class ModeGuiListener implements Listener {

    private final CrystalDefense plugin;
    public ModeGuiListener(CrystalDefense plugin) { this.plugin = plugin; }

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        if (e.getView().getTitle() == null) return;
        if (!ChatColor.stripColor(e.getView().getTitle()).equalsIgnoreCase("CrystalDefense • Modos")) return;

        e.setCancelled(true);
        if (!(e.getWhoClicked() instanceof Player p)) return;
        if (e.getCurrentItem() == null) return;

        var arena = plugin.getAnyRunningArena(); // ou resolva por metadado/seleção corrente
        if (arena == null) {
            plugin.getMessages().send(p, "no-running-arena");
            return;
        }

        Material mat = e.getCurrentItem().getType();
        String title = e.getCurrentItem().getItemMeta() != null ? e.getCurrentItem().getItemMeta().getDisplayName() : "";
        if (mat == Material.AIR || title == null) return;

        GameMode mode = ModeSelectionGUI.mapByTitle(title);
        arena.setMode(mode);
        plugin.getMessages().send(p, "mode-set",
        "%arena%", arena.getId(),
        "%mode%", mode.name());
        p.closeInventory();
    }
}
