package com.tiger.crystaldefense.gui;

import com.tiger.crystaldefense.CrystalDefense;
import com.tiger.crystaldefense.model.Arena;
import com.tiger.crystaldefense.utils.ConfigUtil;
import com.tiger.crystaldefense.utils.GUIItems;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ArenaSelectGUI implements Listener {

    private final CrystalDefense plugin;
    private final ConfigUtil configUtil;
    private final Map<UUID, GUIManager.GUIAction> selectingArena = new HashMap<>();

    public ArenaSelectGUI(CrystalDefense plugin) {
        this.plugin = plugin;
        this.configUtil = plugin.getCfg();

    }

    public void openArenaSelect(Player player, GUIManager.GUIAction action) {
        Inventory gui = GUIItems.createWithBorder("Selecione uma Arena:", 54);

        gui.setItem(4, GUIItems.getCloseItem());

        int slot = 10;
        for (Arena a : plugin.getArenas().all()) {
            if (slot > 53)
                break;
            if (a == null)
                continue;

            ItemStack arenaButton = GUIItems.createButton(
                    Material.BEACON,
                    ChatColor.LIGHT_PURPLE + a.getId(),
                    ChatColor.GRAY + "Clique para selecionar essa arena");

            gui.setItem(slot++, arenaButton);
        }

        player.openInventory(gui);
        selectingArena.put(player.getUniqueId(), action);
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent e) {
        if (!e.getView().getTitle().equalsIgnoreCase("Selecione uma Arena:"))
            return;

        e.setCancelled(true);

        if (!(e.getWhoClicked() instanceof Player player))
            return;

        ItemStack clicked = e.getCurrentItem();
        if (clicked == null || !clicked.hasItemMeta())
            return;

        String name = ChatColor.stripColor(clicked.getItemMeta().getDisplayName());
        if (name.equalsIgnoreCase("Fechar")) {
            player.closeInventory();
        }

        String arenaId = ChatColor.stripColor(clicked.getItemMeta().getDisplayName());
        Arena arena = plugin.getArenas().getArena(arenaId);

        if (arena == null)
            return;

        GUIManager.GUIAction action = selectingArena.remove(player.getUniqueId());
        if (action == null)
            return;

        plugin.getGuiManager().startPendingAction(player, action, arena);

        player.closeInventory();

        switch (action) {
            case SET_CRYSTAL_SPAWN -> player.sendMessage(configUtil.getPrefixPlugin() + ChatColor.AQUA +
                    "Clique em um bloco para definir o spawn do cristal!");
            case SET_MOB_SPAWN -> player.sendMessage(configUtil.getPrefixPlugin() + ChatColor.YELLOW +
                    "Clique em um bloco para definir o spawn dos mobs!");
            default -> player.sendMessage(configUtil.getPrefixPlugin() + ChatColor.GREEN +
                    "Você selecionou a arena '" + arenaId + "'. Agora clique em um bloco!");
        }
    }
}
