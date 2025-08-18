package com.tiger.crystaldefense.command;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;

public class CrystalCommand implements CommandExecutor {

    private final JavaPlugin plugin;

    public CrystalCommand(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sender.sendMessage("Usage: /crystal <subcommand>");
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "create":
                // Logic for creating an arena
                sender.sendMessage("Arena created!");
                break;
            case "remove":
                // Logic for removing an arena
                sender.sendMessage("Arena removed!");
                break;
            case "list":
                // Logic for listing arenas
                sender.sendMessage("Listing arenas...");
                break;
            default:
                sender.sendMessage("Unknown subcommand. Usage: /crystal <create|remove|list>");
                break;
        }
        return true;
    }
}