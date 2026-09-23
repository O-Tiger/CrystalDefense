package com.tiger.crystaldefense.gui;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;


import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import com.tiger.crystaldefense.CrystalDefense;
import com.tiger.crystaldefense.model.Arena;
import com.tiger.crystaldefense.utils.ConfigUtil;
import com.tiger.crystaldefense.utils.GUIItems;
import com.tiger.crystaldefense.utils.MessageUtil;

public class GUIManager implements Listener {

    private final CrystalDefense plugin;
    private final Map<UUID, PendingAction> awaitingClick = new HashMap<>();
    private Inventory gui;
    private ConfigUtil ConfigUtil;
    private MessageUtil MessageUtil;

    public GUIManager(CrystalDefense plugin) {
        this.plugin = plugin;
        this.ConfigUtil = plugin.getCfg();
        this.MessageUtil = plugin.getMessages();
    }

    private record PendingAction(GUIAction action, Arena arena) {
    }

    /**
     * Abre arena GUI principal de arenas
     */
    public void openMainGUI(Player player) {
        gui = GUIItems.createWithBorder("CrystalDefense Arenas", 54);

        for (int i = 0; i < 9; i++) {
            switch (i) {
                case 2 -> gui.setItem(i, GUIItems.getCrystalSpawnItem());
                case 4 -> gui.setItem(i, GUIItems.getArenaItem());
                case 6 -> gui.setItem(i, GUIItems.getMobSpawnItem());
                default -> gui.setItem(i, GUIItems.getBorderItem());
            }
        }
        int slot = 10;
        for (Arena arena : plugin.getArenas().all()) {
            if (slot > 44)
                break;

            gui.setItem(slot++, GUIItems.createButton(Material.BEACON, ChatColor.LIGHT_PURPLE + arena.getId(),
                    "Clique para iniciar arena arena " + arena.getId()));

        }
        player.openInventory(gui);
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent e) {
        PendingAction arenaCreate = new PendingAction(GUIAction.CREATE_ARENA, null);

        if (!e.getView().getTitle().equals("CrystalDefense Arenas"))
            return;

        e.setCancelled(true);

        if (!(e.getWhoClicked() instanceof Player player))
            return;

        ItemStack clicked = e.getCurrentItem();
        if (clicked == null || !clicked.hasItemMeta())
            return;

        String name = clicked.getItemMeta().getDisplayName();
        if (name == null)
            return;

        switch (name) {
            case "§aCriar Arena" -> {
                player.closeInventory();
                player.sendMessage(MessageUtil.get("arena-creation"));
                awaitingClick.put(player.getUniqueId(), arenaCreate);

            }
            case "§bSet Crystal Spawn" -> {
                player.closeInventory();
                plugin.getArenaSelectGUI().openArenaSelect(player, GUIAction.SET_CRYSTAL_SPAWN);
            }
            case "§eSet Mob Spawn" -> {
                player.closeInventory();
                plugin.getArenaSelectGUI().openArenaSelect(player, GUIAction.SET_MOB_SPAWN);
            }
            default -> {
                String arenaId = ChatColor.stripColor(name);
                Arena arena = plugin.getArenas().getArena(arenaId);
                if (arena != null) {
                    player.closeInventory();
                    plugin.getGame().startWave(arena, 1);
                }
            }
        }
    }

    @EventHandler
    public void onPlayerClick(PlayerInteractEvent e) {

        PendingAction pending = awaitingClick.get(e.getPlayer().getUniqueId());
        if (pending == null)
            return;
        if (e.getAction() != Action.RIGHT_CLICK_BLOCK && e.getAction() != Action.LEFT_CLICK_BLOCK)
            return;

        Player player = e.getPlayer();
        Block block = e.getClickedBlock();
        if (block == null)
            return;

        GUIAction action = pending.action();
        Arena arena = pending.arena();

        switch (action) {
            case SET_CRYSTAL_SPAWN -> {
                if (arena != null) {
                    arena.setCrystalLoc(block.getLocation().add(0,1,0));
                    MessageUtil.send(player, "crystal-set", arena);

                } else {
                    MessageUtil.send(player, "no-running-arena", arena);
                }
                finishPendingAction(player);
            }
            case SET_MOB_SPAWN -> {
                if (arena != null) {
                    arena.setSpawn(block.getLocation().add(0,1,0));
                    MessageUtil.send(player, "spawn-set", arena);
                } else {
                    MessageUtil.send(player, "no-running-arena", arena);

                }
                finishPendingAction(player);
            }
            case CREATE_ARENA -> {
                MessageUtil.send(player, "wait-return", arena);
            }
        }
    }

    @EventHandler
    public void onPlayerChat(AsyncPlayerChatEvent e) {
        PendingAction pending = awaitingClick.get(e.getPlayer().getUniqueId());
        if (pending == null || pending.action() != GUIAction.CREATE_ARENA)
        return;
        Arena arena = pending.arena();

        e.setCancelled(true);
        Player player = e.getPlayer();
        String arenaName = e.getMessage();
        if (arenaName.equalsIgnoreCase("cancel") || arenaName.equalsIgnoreCase("cancelar")) {
            awaitingClick.remove(player.getUniqueId());
            MessageUtil.send(player, "arena-cancel", arena);
            return;
        }
        // Cria arena arena
        plugin.getArenas().createArena(arenaName, null, plugin.getCfg().getCrystalBaseHealth());
        awaitingClick.remove(player.getUniqueId());
        player.sendMessage(
                ConfigUtil.getPrefixPlugin() + ChatColor.GREEN + "Arena '" + ChatColor.GOLD + arenaName
                        + ChatColor.GREEN + "' criada com sucesso!");
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        awaitingClick.remove(e.getPlayer().getUniqueId());
    }

    public void startPendingAction(Player player, GUIAction action, Arena arena) {
        awaitingClick.put(player.getUniqueId(), new PendingAction(action, arena));
    }

    public void finishPendingAction(Player player) {
        awaitingClick.remove(player.getUniqueId());
    }

    public enum GUIAction {
        CREATE_ARENA,
        SET_CRYSTAL_SPAWN,
        SET_MOB_SPAWN
    }
}
