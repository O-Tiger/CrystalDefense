package com.tiger.crystaldefense.commands;

import com.tiger.crystaldefense.CrystalDefense;
import com.tiger.crystaldefense.gui.ModeSelectionGUI;

import com.tiger.crystaldefense.model.Arena;
import com.tiger.crystaldefense.model.GameMode;
import com.tiger.crystaldefense.utils.MessageUtil;

import java.util.ArrayList;
import java.util.HashMap;

import org.bukkit.Location;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.entity.EntityType;

public class CrystalCommand implements CommandExecutor, TabCompleter {
    private final CrystalDefense plugin;
    private Arena arena;
    private MessageUtil MessageUtil;

    public CrystalCommand(CrystalDefense plugin) {
        this.plugin = plugin;
        this.MessageUtil = plugin.getMessages();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!sender.hasPermission("crystal.admin")) {
            plugin.getMessages().send(sender, "no-permission", arena);
            return true;
        }
        if (args.length == 0)
            return help(sender);

        String sub = args[0].toLowerCase();
        switch (sub) {
            case "help" -> {
                return help(sender);
            }

            // ===== ARENA =====
            case "create" -> {
                if (args.length < 2) {
                    plugin.getMessages().send(sender, "usage-create", arena);
                    return true;
                }
                Player p = (Player) sender;
                Arena a = plugin.getArenas().createArena(args[1], p.getLocation(),
                        plugin.getCfg().getCrystalBaseHealth());

                plugin.getMessages().send(sender, "arena-created", arena);
                return true;
            }
            case "remove" -> {
                if (args.length < 2) {
                    plugin.getMessages().send(sender, "usage-remove", arena);
                    return true;
                }
                boolean ok = plugin.getArenas().removeArena(args[1]);
                plugin.getMessages().send(sender, ok ? "arena-removed" : "arena-not-found", arena);
                return true;
            }
            case "setspawn" -> {
                if (!(sender instanceof Player p)) {
                    plugin.getMessages().send(sender, "only-ingame", arena);
                    return true;
                }
                if (args.length < 2) {
                    plugin.getMessages().send(sender, "usage-setspawn", arena);
                    return true;
                }
                Arena a = plugin.getArenas().getArena(args[1]);
                if (a == null) {
                    plugin.getMessages().send(sender, "arena-not-found", arena);
                    return true;
                }
                a.setSpawn(p.getLocation());
                plugin.getMessages().send(sender, "spawn-set", arena);
                return true;
            }
            case "setcrystal" -> {
                if (!(sender instanceof Player p)) {
                    plugin.getMessages().send(sender, "only-ingame", arena);
                    return true;
                }
                if (args.length < 2) {
                    plugin.getMessages().send(sender, "usage-setcrystal", arena);
                    return true;
                }
                Arena a = plugin.getArenas().getArena(args[1]);
                if (a == null) {
                    plugin.getMessages().send(sender, "arena-not-found", arena);
                    return true;
                }
                Location l = p.getLocation().getBlock().getLocation();
                a.setCrystalLoc(l);
                plugin.getMessages().send(sender, "crystal-set", a,
                        "%x%", String.valueOf(l.getBlockX()),
                        "%y%", String.valueOf(l.getBlockY()),
                        "%z%", String.valueOf(l.getBlockZ()));
                return true;
            }
            case "mode" -> {
                if (args.length < 3) {
                    plugin.getMessages().send(sender, "usage-mode", arena);
                    return true;
                }
                Arena a = plugin.getArenas().getArena(args[1]);
                if (a == null) {
                    plugin.getMessages().send(sender, "arena-not-found", arena);
                    return true;
                }
                try {
                    GameMode m = GameMode.valueOf(args[2].toUpperCase());
                    a.setMode(m);
                    plugin.getMessages().send(sender, "mode-set", arena);
                } catch (IllegalArgumentException ex) {
                    plugin.getMessages().send(sender, "mode-invalid", arena);
                }
                return true;
            }
            case "info" -> {
                if (!(sender instanceof Player p)) {
                    plugin.getMessages().send(sender, "only-ingame", arena);
                    return true;
                }
                Arena a = plugin.getAnyRunningArena();
                if (a == null) {
                    plugin.getMessages().send(sender, "no-running-arena", arena);
                    return true;
                }
                ModeSelectionGUI.open(p, a);
                return true;
            }
            case "gui" -> {
                if (!(sender instanceof Player p)) {
                    plugin.getMessages().send(sender, "only-ingame", arena);
                    return true;
                }
                // Se quiser mostrar todas as arenas
                plugin.getGuiManager().openMainGUI(p);
                return true;
            }

            // ===== WAVES =====
            case "start" -> {
                if (args.length < 3) {
                    plugin.getMessages().send(sender, "usage-start", arena);
                    return true;
                }
                Arena a = plugin.getArenas().getArena(args[1]);
                if (a == null) {
                    plugin.getMessages().send(sender, "arena-not-found", arena);
                    return true;
                }
                int wave = Integer.parseInt(args[2]);
                plugin.getGame().startWave(a, wave);
                plugin.getMessages().send(sender, "wave-start", arena);
                return true;
            }
            case "stop" -> {
                if (args.length < 2) {
                    plugin.getMessages().send(sender, "usage-stop", arena);
                    return true;
                }
                Arena a = plugin.getArenas().getArena(args[1]);
                if (a == null) {
                    plugin.getMessages().send(sender, "arena-not-found", arena);
                    return true;
                }
                plugin.getGame().stop(a);
                plugin.getMessages().send(sender, "arena-stopped", arena);
                return true;
            }
            case "freeze" -> {
                if (args.length < 2) {
                    plugin.getMessages().send(sender, "usage-freeze", arena);
                    return true;
                }
                Arena a = plugin.getArenas().getArena(args[1]);
                if (a == null) {
                    plugin.getMessages().send(sender, "arena-not-found", arena);
                    return true;
                }
                a.setPaused(true);
                plugin.getMessages().send(sender, "arena-frozen", arena);
                return true;
            }
            case "resume" -> {
                if (args.length < 2) {
                    plugin.getMessages().send(sender, "usage-resume", arena);
                    return true;
                }
                Arena a = plugin.getArenas().getArena(args[1]);
                if (a == null) {
                    plugin.getMessages().send(sender, "arena-not-found", arena);
                    return true;
                }
                a.setPaused(false);
                plugin.getMessages().send(sender, "arena-resumed", arena);
                return true;
            }
            case "complete" -> {
                if (args.length < 2) {
                    plugin.getMessages().send(sender, "usage-complete", arena);
                    return true;
                }
                Arena a = plugin.getArenas().getArena(args[1]);
                if (a == null) {
                    plugin.getMessages().send(sender, "arena-not-found", arena);
                    return true;
                }
                plugin.getGame().nextWave(a);
                plugin.getMessages().send(sender, "wave-complete", arena);
                return true;
            }
            // edição dinâmica de waves
            case "wave" -> {
                if (args.length < 2) {
                    waveHelp(sender);
                    return true;
                }
                String subw = args[1].toLowerCase();
                switch (subw) {
                    case "create" -> {
                        if (args.length < 3) {
                            plugin.getMessages().send(sender, "usage-wave-create", arena);
                            return true;
                        }
                        int index = Integer.parseInt(args[2]);
                        plugin.getWaves().createIfAbsent(index);
                        plugin.getMessages().send(sender, "wave-created", arena);
                        return true;
                    }
                    case "setmob" -> {
                        if (args.length < 7) {
                            plugin.getMessages().send(sender, "usage-wave-setmob", arena);
                            return true;
                        }
                        int index = Integer.parseInt(args[2]);
                        EntityType type = EntityType.valueOf(args[3].toUpperCase());
                        int amount = Integer.parseInt(args[4]);
                        double hp = Double.parseDouble(args[5]);
                        double dmg = Double.parseDouble(args[6]);
                        plugin.getWaves().setMob(index, type, amount, hp, dmg, 0.0, new HashMap<>(), new ArrayList<>(),
                                5, 1, 7);
                        plugin.getMessages().send(sender, "wave-mob-set", arena);
                    }
                    case "removemob" -> {
                        if (args.length < 4) {
                            plugin.getMessages().send(sender, "usage-wave-removemob", arena);;
                        }
                        int index = Integer.parseInt(args[2]);
                        EntityType type = EntityType.valueOf(args[3].toUpperCase());
                        plugin.getWaves().removeMob(index, type);
                        plugin.getMessages().send(sender, "wave-mob-removed",arena);
                    }
                    case "reward" -> {
                        if (args.length < 4) {
                            plugin.getMessages().send(sender, "usage-wave-reward", arena);
                            return true;
                        }
                        int index = Integer.parseInt(args[2]);
                        int points = Integer.parseInt(args[3]);
                        plugin.getWaves().setRewardPoints(index, points);
                        plugin.getMessages().send(sender, "wave-reward-set", arena
                            );

                    }
                    default -> waveHelp(sender);
                }
                return true;
            }

            // ===== MISC =====
            case "reload" -> {
                plugin.reloadConfig();
                plugin.reloadWaves();
                plugin.getMessages().send(sender, "reloaded", arena);
                return true;
            }
            case "save" -> {
                plugin.saveConfig();
                plugin.saveWaves();
                plugin.getMessages().send(sender, "saved", arena);
                return true;
            }
            case "points" -> {
                if (!(sender instanceof Player p)) {
                    plugin.getMessages().send(sender, "only-ingame", arena);
                    return true;
                }
                int pts = plugin.getPoints().get(p);
                plugin.getMessages().send(sender, "your-points", arena);
                return true;
            }
            case "rewardexp" -> {
                if (args.length < 4) {
                    plugin.getMessages().send(sender, "usage-rewardexp", arena);
                    return true;
                }
                int index = Integer.parseInt(args[2]);
                int exp = Integer.parseInt(args[3]);
                plugin.getWaves().createIfAbsent(index);
                plugin.getWaves().getBacking().set("waves." + index + ".rewards.exp", exp);
                plugin.getMessages().send(sender, "wave-reward-exp", arena
                        /* "%wave%", String.valueOf(index),
                        "%exp%", String.valueOf(exp) */);
                return true;
            }
            case "rewardmoney" -> {
                if (args.length < 4) {
                    plugin.getMessages().send(sender, "usage-rewardmoney", arena);
                    return true;
                }
                int index = Integer.parseInt(args[2]);
                int money = Integer.parseInt(args[3]);
                plugin.getWaves().createIfAbsent(index);
                plugin.getWaves().getBacking().set("waves." + index + ".rewards.money", money);
                plugin.getMessages().send(sender, "wave-reward-money", arena);
                return true;
            }
            case "bosswave" -> {
                if (args.length < 5) {
                    plugin.getMessages().send(sender, "usage-bosswave", arena);
                    return true;
                }
                int every = Integer.parseInt(args[2]);
                String boss = args[3];
                double mult = Double.parseDouble(args[4]);

                plugin.getWaves().getBacking().set("waves.boss-wave.every", every);
                plugin.getWaves().getBacking().set("waves.boss-wave.boss", boss);
                plugin.getWaves().getBacking().set("waves.boss-wave.health-multiplier", mult);
                plugin.getMessages().send(sender, "bosswave-set", arena
                   /*      "%every%", String.valueOf(every),
                        "%boss%", boss,
                        "%mult%", String.valueOf(mult) */);
                return true;
            }

        }
        return true;
    }

    private boolean help(CommandSender s) {
        plugin.getMessages().send(s, "help", arena);
        return true;
    }

    private void waveHelp(CommandSender s) {
        plugin.getMessages().send(s, "help-wave", arena);
    }

    @Override
    public java.util.List<String> onTabComplete(CommandSender sender, Command cmd, String alias, String[] args) {
        java.util.List<String> out = new java.util.ArrayList<>();
        if (args.length == 1) {
            out.addAll(java.util.List.of("help", "create", "remove", "setspawn", "setcrystal", "mode", "gui",
                    "start", "stop", "freeze", "resume", "complete", "wave", "reload", "save", "points", "info"));
        } else if (args.length == 2 && args[0].equalsIgnoreCase("wave")) {
            out.addAll(java.util.List.of("create", "setmob", "removemob", "reward", "rewardexp", "rewardmoney",
                    "bosswave"));
        } else if (args.length == 3 && args[0].equalsIgnoreCase("mode")) {
            out.addAll(java.util.List.of("solo", "coop", "competitive", "pvp"));
        }
        return out;
    }
}
