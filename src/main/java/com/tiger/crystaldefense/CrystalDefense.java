package com.tiger.crystaldefense;

import com.tiger.crystaldefense.api.CrystalDefenseAPI;
import com.tiger.crystaldefense.arena.ArenaManager;
import com.tiger.crystaldefense.commands.CrystalCommand;
import com.tiger.crystaldefense.game.GameController;
import com.tiger.crystaldefense.game.UpgradeManager;
import com.tiger.crystaldefense.listeners.*;
import com.tiger.crystaldefense.model.Arena;
import com.tiger.crystaldefense.placeholders.CrystalExpansion;
import com.tiger.crystaldefense.points.PointService;
import com.tiger.crystaldefense.utils.MessageUtil;
import com.tiger.crystaldefense.wave.WaveManager;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.event.Listener;
import org.bukkit.plugin.ServicePriority;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

@SuppressWarnings("unused")
public class CrystalDefense extends JavaPlugin implements CrystalDefenseAPI {
    private ArenaManager arenas;
    private WaveManager waves;
    private GameController game;
    private UpgradeManager upgrades;
    private PointService points;
    private FileConfiguration wavesCfg;
    private TickTask tickTask;
    private Economy economy;
    private FileConfiguration messagesCfg;
    private MessageUtil messages;

    @Override

    public void onEnable() {
        saveDefaultConfig();
        saveResource("messages.yml", false);
        saveResource("waves.yml", false);

        this.waves = new WaveManager(this, YamlConfiguration.loadConfiguration(new File(getDataFolder(), "waves.yml")));
        this.waves = new WaveManager(this, wavesCfg);
        this.messagesCfg = YamlConfiguration.loadConfiguration(new File(getDataFolder(), "messages.yml"));
        this.messages = new MessageUtil(messagesCfg);

        double baseHealth = getConfig().getDouble("crystal.base-health", 1000);
        boolean allowPlayerDamage = getConfig().getBoolean("settings.allow-crystal-damage-by-player", false);

        this.arenas = new ArenaManager(baseHealth);
        int perKill = getConfig().getInt("points.per-kill", 10);
        this.game = new GameController(this);
        this.points = new PointService();
        this.upgrades = new UpgradeManager(this, points);

        var command = getCommand("crystal");
        var exec = new CrystalCommand(this);
        command.setExecutor(exec);
        command.setTabCompleter(exec);

        register(
                new PlayerKillListener(this),
                new PlayerJoinListener(this),
                new CrystalBreakListener(this),
                new MobTargetListener(this),
                new PvPListener(this),
                new ModeGuiListener(this));

        this.tickTask = new TickTask(this);
        this.tickTask.start();

        // Vault (opcional)
        if (Bukkit.getPluginManager().isPluginEnabled("Vault")) {
            var rsp = getServer().getServicesManager().getRegistration(Economy.class);
            if (rsp != null)
                economy = rsp.getProvider();
        }

        // PlaceholderAPI expansion
        if (Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI")) {
            new CrystalExpansion(this).register();
        }

        // Expor API via ServicesManager
        getServer().getServicesManager().register(CrystalDefenseAPI.class, this, this, ServicePriority.Normal);

        getLogger().info("CrystalDefense habilitado.");
    }

    @Override
    public void onDisable() {
        if (tickTask != null)
            tickTask.stop();
        for (Arena a : arenas.all())
            a.removeVisuals();
        getLogger().info("CrystalDefense desabilitado.");
    }

    public ArenaManager getArenas() {
        return arenas;
    }

    public WaveManager getWaves() {
        return waves;
    }

    public GameController getGame() {
        return game;
    }

    public UpgradeManager getUpgrades() {
        return upgrades;
    }

    public PointService getPoints() {
        return points;
    }

    public Economy getEconomy() {
        return economy;
    }

    public void reloadWaves() {
        try {
            wavesCfg.save(new File(getDataFolder(), "waves.yml"));
        } catch (IOException ignored) {
        }
        this.waves = new WaveManager(this, YamlConfiguration.loadConfiguration(new File(getDataFolder(), "waves.yml")));

    }

    public void register(Listener... ls) {
        for (Listener l : ls)
            Bukkit.getPluginManager().registerEvents(l, this);
    }

    public Arena findArenaByCrystalEntity(UUID uuid) {
        for (Arena a : arenas.all()) {
            var target = a.getOrCreateCrystalTarget();
            if (target != null && target.getUniqueId().equals(uuid))
                return a;
        }
        return null;
    }

    public Arena findArenaByWorld(World w) {
        for (Arena a : arenas.all()) {
            if (a.getCrystalLoc() != null && a.getCrystalLoc().getWorld() == w)
                return a;
        }
        return null;
    }

    public Arena getAnyRunningArena() {
        for (Arena a : arenas.all())
            if (a.isRunning())
                return a;
        return null;
    }

    // ===== API impl =====
    @Override
    public com.tiger.crystaldefense.model.Arena getArena(String id) {
        return arenas.getArena(id);
    }

    @Override
    public boolean startArena(String id, int wave) {
        var a = arenas.getArena(id);
        if (a == null || a.isRunning())
            return false;
        game.startWave(a, wave);
        return true;
    }

    @Override
    public void stopArena(String id) {
        var a = arenas.getArena(id);
        if (a != null)
            game.stop(a);
    }

    @Override
    public int getPlayerPoints(org.bukkit.entity.Player player) {
        return points.get(player);
    }

    @Override
    public void addPlayerPoints(org.bukkit.entity.Player player, int amount) {
        points.add(player, amount);
    }

    @Override
    public int getCurrentWave(String id) {
        var a = arenas.getArena(id);
        return a == null ? 0 : a.getCurrentWave();
    }

    @Override
    public double getCrystalHealth(String id) {
        var a = arenas.getArena(id);
        return a == null ? 0 : a.getCrystalHealth();
    }

    public MessageUtil getMessages() {
        return messages;
    }
}
