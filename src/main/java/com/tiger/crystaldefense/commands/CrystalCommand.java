package com.tiger.crystaldefense.commands;

import com.tiger.crystaldefense.CrystalDefense;
import com.tiger.crystaldefense.gui.ModeSelectionGUI;
import com.tiger.crystaldefense.model.GameMode;

import java.util.ArrayList;
import java.util.HashMap;

import org.bukkit.Location;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.entity.EntityType;

public class CrystalCommand implements CommandExecutor, TabCompleter {
    private final CrystalDefense plugin;

    public CrystalCommand(CrystalDefense plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!sender.hasPermission("crystal.admin")) {
            plugin.getMessages().send(sender, "no-permission");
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
                    plugin.getMessages().send(sender, "usage-create");
                    return true;
                }
                Player p = (Player) sender;

                var a = plugin.getArenas().createArena(args[1], p.getLocation(),
                        plugin.getCfg().getCrystalBaseHealth());
                plugin.getMessages().send(sender, "arena-created", "%arena%", a.getId());
                return true;
            }
            case "remove" -> {
                if (args.length < 2) {
                    plugin.getMessages().send(sender, "usage-remove");
                    return true;
                }
                boolean ok = plugin.getArenas().removeArena(args[1]);
                plugin.getMessages().send(sender, ok ? "arena-removed" : "arena-not-found");
                return true;
            }
            case "setspawn" -> {
                if (!(sender instanceof Player p)) {
                    plugin.getMessages().send(sender, "only-ingame");
                    return true;
                }
                if (args.length < 2) {
                    plugin.getMessages().send(sender, "usage-setspawn");
                    return true;
                }
                var a = plugin.getArenas().getArena(args[1]);
                if (a == null) {
                    plugin.getMessages().send(sender, "arena-not-found");
                    return true;
                }
                a.setSpawn(p.getLocation());
                plugin.getMessages().send(sender, "spawn-set");
                return true;
            }
            case "setcrystal" -> {
                if (!(sender instanceof Player p)) {
                    plugin.getMessages().send(sender, "only-ingame");
                    return true;
                }
                if (args.length < 2) {
                    plugin.getMessages().send(sender, "usage-setcrystal");
                    return true;
                }
                var a = plugin.getArenas().getArena(args[1]);
                if (a == null) {
                    plugin.getMessages().send(sender, "arena-not-found");
                    return true;
                }
                Location l = p.getLocation().getBlock().getLocation();
                a.setCrystalLoc(l);
                a.getOrCreateCrystalTarget();
                a.getOrCreateCrystalVisual();
                plugin.getMessages().send(sender, "crystal-set",
                        "%x%", String.valueOf(l.getBlockX()),
                        "%y%", String.valueOf(l.getBlockY()),
                        "%z%", String.valueOf(l.getBlockZ()));
                return true;
            }
            case "mode" -> {
                if (args.length < 3) {
                    plugin.getMessages().send(sender, "usage-mode");
                    return true;
                }
                var a = plugin.getArenas().getArena(args[1]);
                if (a == null) {
                    plugin.getMessages().send(sender, "arena-not-found");
                    return true;
                }
                try {
                    GameMode m = GameMode.valueOf(args[2].toUpperCase());
                    a.setMode(m);
                    plugin.getMessages().send(sender, "mode-set",
                            "%arena%", a.getId(),
                            "%mode%", m.name());
                } catch (IllegalArgumentException ex) {
                    plugin.getMessages().send(sender, "mode-invalid");
                }
                return true;
            }
            case "gui" -> {
                if (!(sender instanceof Player p)) {
                    plugin.getMessages().send(sender, "only-ingame");
                    return true;
                }
                var a = plugin.getAnyRunningArena();
                if (a == null) {
                    plugin.getMessages().send(sender, "no-running-arena");
                    return true;
                }
                ModeSelectionGUI.open(p, a);
                return true;
            }

            // ===== WAVES =====
            case "start" -> {
                if (args.length < 3) {
                    plugin.getMessages().send(sender, "usage-start");
                    return true;
                }
                var a = plugin.getArenas().getArena(args[1]);
                if (a == null) {
                    plugin.getMessages().send(sender, "arena-not-found");
                    return true;
                }
                int wave = Integer.parseInt(args[2]);
                plugin.getGame().startWave(a, wave);
                plugin.getMessages().send(sender, "wave-start", "%wave%", String.valueOf(wave));
                return true;
            }
            case "stop" -> {
                if (args.length < 2) {
                    plugin.getMessages().send(sender, "usage-stop");
                    return true;
                }
                var a = plugin.getArenas().getArena(args[1]);
                if (a == null) {
                    plugin.getMessages().send(sender, "arena-not-found");
                    return true;
                }
                plugin.getGame().stop(a);
                plugin.getMessages().send(sender, "arena-stopped");
                return true;
            }
            case "freeze" -> {
                if (args.length < 2) {
                    plugin.getMessages().send(sender, "usage-freeze");
                    return true;
                }
                var a = plugin.getArenas().getArena(args[1]);
                if (a == null) {
                    plugin.getMessages().send(sender, "arena-not-found");
                    return true;
                }
                a.setPaused(true);
                plugin.getMessages().send(sender, "arena-frozen");
                return true;
            }
            case "resume" -> {
                if (args.length < 2) {
                    plugin.getMessages().send(sender, "usage-resume");
                    return true;
                }
                var a = plugin.getArenas().getArena(args[1]);
                if (a == null) {
                    plugin.getMessages().send(sender, "arena-not-found");
                    return true;
                }
                a.setPaused(false);
                plugin.getMessages().send(sender, "arena-resumed");
                return true;
            }
            case "complete" -> {
                if (args.length < 2) {
                    plugin.getMessages().send(sender, "usage-complete");
                    return true;
                }
                var a = plugin.getArenas().getArena(args[1]);
                if (a == null) {
                    plugin.getMessages().send(sender, "arena-not-found");
                    return true;
                }
                plugin.getGame().nextWave(a);
                plugin.getMessages().send(sender, "wave-complete");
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
                            plugin.getMessages().send(sender, "usage-wave-create");
                            return true;
                        }
                        int index = Integer.parseInt(args[2]);
                        plugin.getWaves().createIfAbsent(index);
                        plugin.getMessages().send(sender, "wave-created", "%wave%", String.valueOf(index));
                        return true;
                    }
                    case "setmob" -> {
                        if (args.length < 7) {
                            plugin.getMessages().send(sender, "usage-wave-setmob");
                            return true;
                        }
                        int index = Integer.parseInt(args[2]);
                        EntityType type = EntityType.valueOf(args[3].toUpperCase());
                        int amount = Integer.parseInt(args[4]);
                        double hp = Double.parseDouble(args[5]);
                        double dmg = Double.parseDouble(args[6]);
                        plugin.getWaves().setMob(index, type, amount, hp, dmg, 0.0, new HashMap<>(), new ArrayList<>(),
                                5, 1, 7);
                        plugin.getMessages().send(sender, "wave-mob-set",
                                "%wave%", String.valueOf(index),
                                "%mob%", type.name(),
                                "%amount%", String.valueOf(amount));
                        return true;
                    }
                    case "removemob" -> {
                        if (args.length < 4) {
                            plugin.getMessages().send(sender, "usage-wave-removemob");
                            return true;
                        }
                        int index = Integer.parseInt(args[2]);
                        EntityType type = EntityType.valueOf(args[3].toUpperCase());
                        plugin.getWaves().removeMob(index, type);
                        plugin.getMessages().send(sender, "wave-mob-removed",
                                "%wave%", String.valueOf(index),
                                "%mob%", type.name());
                        return true;
                    }
                    case "reward" -> {
                        if (args.length < 4) {
                            plugin.getMessages().send(sender, "usage-wave-reward");
                            return true;
                        }
                        int index = Integer.parseInt(args[2]);
                        int points = Integer.parseInt(args[3]);
                        plugin.getWaves().setRewardPoints(index, points);
                        plugin.getMessages().send(sender, "wave-reward-set",
                                "%wave%", String.valueOf(index),
                                "%points%", String.valueOf(points));
                        return true;
                    }
                    default -> waveHelp(sender);
                }
                return true;
            }

            // ===== MISC =====
            case "reload" -> {
                plugin.reloadConfig();
                plugin.reloadWaves();
                plugin.getMessages().send(sender, "reloaded");
                return true;
            }
            case "save" -> {
                plugin.saveConfig();
                plugin.saveWaves();
                plugin.getMessages().send(sender, "saved");
                return true;
            }
            case "points" -> {
                if (!(sender instanceof Player p)) {
                    plugin.getMessages().send(sender, "only-ingame");
                    return true;
                }
                int pts = plugin.getPoints().get(p);
                plugin.getMessages().send(sender, "your-points", "%points%", String.valueOf(pts));
                return true;
            }
            case "rewardexp" -> {
                if (args.length < 4) {
                    plugin.getMessages().send(sender, "usage-rewardexp");
                    return true;
                }
                int index = Integer.parseInt(args[2]);
                int exp = Integer.parseInt(args[3]);
                plugin.getWaves().createIfAbsent(index);
                plugin.getWaves().getBacking().set("waves." + index + ".rewards.exp", exp);
                plugin.getMessages().send(sender, "wave-reward-exp",
                        "%wave%", String.valueOf(index),
                        "%exp%", String.valueOf(exp));
                return true;
            }
            case "rewardmoney" -> {
                if (args.length < 4) {
                    plugin.getMessages().send(sender, "usage-rewardmoney");
                    return true;
                }
                int index = Integer.parseInt(args[2]);
                int money = Integer.parseInt(args[3]);
                plugin.getWaves().createIfAbsent(index);
                plugin.getWaves().getBacking().set("waves." + index + ".rewards.money", money);
                plugin.getMessages().send(sender, "wave-reward-money",
                        "%wave%", String.valueOf(index),
                        "%money%", String.valueOf(money));
                return true;
            }
            case "bosswave" -> {
                if (args.length < 5) {
                    plugin.getMessages().send(sender, "usage-bosswave");
                    return true;
                }
                int every = Integer.parseInt(args[2]);
                String boss = args[3];
                double mult = Double.parseDouble(args[4]);

                plugin.getWaves().getBacking().set("waves.boss-wave.every", every);
                plugin.getWaves().getBacking().set("waves.boss-wave.boss", boss);
                plugin.getWaves().getBacking().set("waves.boss-wave.health-multiplier", mult);
                plugin.getMessages().send(sender, "bosswave-set",
                        "%every%", String.valueOf(every),
                        "%boss%", boss,
                        "%mult%", String.valueOf(mult));
                return true;
            }

        }
        return true;
    }

    private boolean help(CommandSender s) {
        plugin.getMessages().send(s, "help");
        return true;
    }

    private void waveHelp(CommandSender s) {
        plugin.getMessages().send(s, "help-wave");
    }

    @Override
    public java.util.List<String> onTabComplete(CommandSender sender, Command cmd, String alias, String[] args) {
        java.util.List<String> out = new java.util.ArrayList<>();
        if (args.length == 1) {
            out.addAll(java.util.List.of("help", "create", "remove", "setspawn", "setcrystal", "mode", "gui",
                    "start", "stop", "freeze", "resume", "complete", "wave", "reload", "save", "points"));
        } else if (args.length == 2 && args[0].equalsIgnoreCase("wave")) {
            out.addAll(java.util.List.of("create", "setmob", "removemob", "reward", "rewardexp", "rewardmoney",
                    "bosswave"));
        } else if (args.length == 3 && args[0].equalsIgnoreCase("mode")) {
            out.addAll(java.util.List.of("solo", "coop", "competitive", "pvp"));
        }
        return out;
    }
}
