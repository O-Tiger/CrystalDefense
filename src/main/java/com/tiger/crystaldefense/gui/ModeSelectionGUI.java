package com.tiger.crystaldefense.gui;

import com.tiger.crystaldefense.game.GameMode;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class ModeSelectionGUI {
    public static void open(Player player, String arenaName) {
        Inventory gui = Bukkit.createInventory(null, 9, "Selecionar Modo");

        gui.setItem(1, createItem(Material.EMERALD, "§aSolo", "Defenda sozinho seu cristal."));
        gui.setItem(3, createItem(Material.DIAMOND, "§bCoop", "Todos protegem um cristal juntos."));
        gui.setItem(5, createItem(Material.GOLD_INGOT, "§eCompetitivo", "Um cristal, mas upgrades individuais."));
        gui.setItem(7, createItem(Material.NETHERITE_SWORD, "§cPvP", "Cada jogador tem seu cristal."));

        player.openInventory(gui);
    }

    private static ItemStack createItem(Material material, String name, String lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(name);
        meta.setLore(java.util.Arrays.asList(lore));
        item.setItemMeta(meta);
        return item;
    }
}
