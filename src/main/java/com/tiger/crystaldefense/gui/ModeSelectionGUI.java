package com.tiger.crystaldefense.gui;

import com.tiger.crystaldefense.model.Arena;
import com.tiger.crystaldefense.model.GameMode;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;
@SuppressWarnings("deprecation")
public final class ModeSelectionGUI {

    public static void open(Player p, Arena arena) {
        Inventory inv = Bukkit.createInventory(null, 27, "CrystalDefense • Modos");

        inv.setItem(10, item(Material.DIAMOND_SWORD, "§bSOLO", List.of("§7Defenda o cristal sozinho.")));
        inv.setItem(11, item(Material.DIAMOND_CHESTPLATE, "§aCOOP", List.of("§7Todos cooperam.")));
        inv.setItem(12, item(Material.GOLD_INGOT, "§6COMPETITIVE", List.of("§7Times pontuam separadamente.")));
        inv.setItem(13, item(Material.NETHERITE_SWORD, "§cPVP", List.of("§7Dano entre jogadores habilitado.")));

        // info
        inv.setItem(16, item(Material.BEACON, "§fArena: §b" + arena.getId(),
                List.of("§7Cristal: §f" + (int) arena.getCrystalHealth() + "/" + (int) arena.getCrystalMaxHealth(),
                        "§7Wave atual: §f" + arena.getCurrentWave(),
                        "§7Modo atual: §f" + arena.getMode().name())));

        p.openInventory(inv);
    }

    private static ItemStack item(Material m, String name, List<String> lore) {
        ItemStack it = new ItemStack(m);
        ItemMeta im = it.getItemMeta();
        im.setDisplayName(name);
        im.setLore(lore);
        it.setItemMeta(im);
        return it;
    }

    // Handler simples (registre no Listener abaixo)
    public static GameMode mapByTitle(String title) {
        String t = org.bukkit.ChatColor.stripColor(title).toUpperCase();
        if (t.contains("SOLO"))
            return GameMode.SOLO;
        if (t.contains("COOP"))
            return GameMode.COOP;
        if (t.contains("COMPETITIVE"))
            return GameMode.COMPETITIVE;
        if (t.contains("PVP"))
            return GameMode.PVP;
        return GameMode.SOLO;
    }
}
