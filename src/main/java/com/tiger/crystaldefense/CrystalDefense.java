package com.tiger.crystaldefense;

import org.bukkit.plugin.java.JavaPlugin;
import com.tiger.crystaldefense.command.CrystalCommand;
import com.tiger.crystaldefense.listener.PlayerJoinListener;
import com.tiger.crystaldefense.listener.CrystalBreakListener;
import com.tiger.crystaldefense.manager.ArenaManager;
import com.tiger.crystaldefense.manager.GameManager;

public class CrystalDefense extends JavaPlugin {

    private static CrystalDefense instance;
    private ArenaManager arenaManager;
    private GameManager gameManager;

    @Override
    public void onEnable() {
        instance = this;
        arenaManager = new ArenaManager();
        gameManager = new GameManager();

        getCommand("crystal").setExecutor(new CrystalCommand());
        getServer().getPluginManager().registerEvents(new PlayerJoinListener(), this);
        getServer().getPluginManager().registerEvents(new CrystalBreakListener(), this);

        // Load configurations and initialize managers
        saveDefaultConfig();
        // Additional initialization logic can go here
    }

    @Override
    public void onDisable() {
        // Cleanup logic can go here
    }

    public static CrystalDefense getInstance() {
        return instance;
    }

    public ArenaManager getArenaManager() {
        return arenaManager;
    }

    public GameManager getGameManager() {
        return gameManager;
    }
}