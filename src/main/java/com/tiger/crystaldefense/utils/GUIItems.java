package com.tiger.crystaldefense.utils;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Collections;

public class GUIItems {

    private static final ItemStack CLOSE_ITEM;
    private static final ItemStack NEXT_PAGE_ITEM;
    private static final ItemStack PREVIOUS_PAGE_ITEM;
    private static final ItemStack EMPTY_ITEM;
    private static final ItemStack BORDER_ITEM;
    private static final ItemStack RED_EMPTY_ITEM;
    private static final ItemStack CRYSTAL_SPAWN_ITEM;
    private static final ItemStack MOBS_SPAWN_ITEM;
    private static final ItemStack CREATE_ARENA_ITEM;

    static {
        // Botões (interativos)
        CLOSE_ITEM = createButton(Material.BARRIER, ChatColor.RED + "Fechar", "Cancela a ação atual");
        NEXT_PAGE_ITEM = createButton(Material.ARROW, ChatColor.GREEN + "Próxima Página", "");
        PREVIOUS_PAGE_ITEM = createButton(Material.ARROW, ChatColor.YELLOW + "Página Anterior", "");
        CRYSTAL_SPAWN_ITEM = createButton(Material.END_CRYSTAL, ChatColor.AQUA + "Set Crystal Spawn",
                "Clique em um bloco para definir o Cristal");
        MOBS_SPAWN_ITEM = createButton(Material.SPAWNER, ChatColor.YELLOW + "Set Mob Spawn",
                        "Clique em um bloco para definir");
        CREATE_ARENA_ITEM = createButton(Material.OAK_SIGN, ChatColor.GREEN + "Criar Arena",
                "Clique para criar uma nova arena");

        // Itens decorativos (sem lore, nome vazio)
        EMPTY_ITEM = createDecor(Material.LIGHT_GRAY_STAINED_GLASS_PANE);
        BORDER_ITEM = createDecor(Material.BLACK_STAINED_GLASS_PANE);
        RED_EMPTY_ITEM = createDecor(Material.RED_STAINED_GLASS_PANE);
    }

    /**
     * Cria um botão interativo (com nome/lore).
     */
    public static ItemStack createButton(Material material, String name, String lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            if (name != null && !name.isEmpty()) {
                meta.setDisplayName(name);
            }
            if (lore != null && !lore.isEmpty()) {
                meta.setLore(Collections.singletonList(lore));
            }
            item.setItemMeta(meta);
        }
        return item;
    }

    /**
     * Cria um item decorativo (sem interação).
     */
    public static ItemStack createDecor(Material material) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(" "); 
            item.setItemMeta(meta);
        }
        return item;
    }

    // MARK: ========== UTILS ==========

    public static void fillBorders(Inventory inv, ItemStack item) {
        int size = inv.getSize();
        int rows = size / 9;

        for (int col = 0; col < 9; col++) {
            inv.setItem(col, item); 
            inv.setItem((rows - 1) * 9 + col, item); // linha de baixo
        }
        for (int row = 0; row < rows; row++) {
            inv.setItem(row * 9, item); // esquerda
            inv.setItem(row * 9 + 8, item); // direita
        }
    }

    /**
     * Preenche tudo com um item (ex: fundo de vidro).
     */
    public static void fillAll(Inventory inv, ItemStack item) {
        for (int i = 0; i < inv.getSize(); i++) {
            inv.setItem(i, item);
        }
    }

    /**
     * Cria inventário já com borda preta padrão.
     */
    public static Inventory createWithBorder(String title, int size) {
        Inventory inv = Bukkit.createInventory(null, size, title);
        fillAll(inv, RED_EMPTY_ITEM);
        fillBorders(inv, BORDER_ITEM);
        return inv;
    }


    // MARK: Getters
    public static ItemStack getCloseItem() {
        return CLOSE_ITEM.clone();
    }

    public static ItemStack getNextPageItem() {
        return NEXT_PAGE_ITEM.clone();
    }

    public static ItemStack getPreviousPageItem() {
        return PREVIOUS_PAGE_ITEM.clone();
    }

    public static ItemStack getEmptyItem() {
        return EMPTY_ITEM.clone();
    }

    public static ItemStack getBorderItem() {
        return BORDER_ITEM.clone();
    }

    public static ItemStack getRedEmptyItem() {
        return RED_EMPTY_ITEM.clone();
    }

    public static ItemStack getCrystalSpawnItem() {
        return CRYSTAL_SPAWN_ITEM.clone();

    }

    public static ItemStack getMobSpawnItem() {
        return MOBS_SPAWN_ITEM.clone();
    }

    public static ItemStack getArenaItem() {
        return CREATE_ARENA_ITEM.clone();
    }
}
