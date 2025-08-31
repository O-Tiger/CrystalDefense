package com.tiger.crystaldefense;

import com.tiger.crystaldefense.placeholders.CrystalExpansion;
import com.tiger.crystaldefense.commands.CrystalCommand;
import com.tiger.crystaldefense.api.CrystalDefenseAPI;
import com.tiger.crystaldefense.game.GameController;
import com.tiger.crystaldefense.game.UpgradeManager;
import com.tiger.crystaldefense.points.PointService;
import com.tiger.crystaldefense.arena.ArenaManager;
import com.tiger.crystaldefense.utils.ConfigUtil;
import com.tiger.crystaldefense.utils.MessageUtil;
import com.tiger.crystaldefense.wave.WaveManager;
import com.tiger.crystaldefense.model.Arena;
import com.tiger.crystaldefense.listeners.*;

import net.milkbowl.vault.economy.Economy;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.ServicePriority;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.event.Listener;
import org.bukkit.entity.Player;
import org.bukkit.Bukkit;
import org.bukkit.World;

import java.io.IOException;
import java.util.UUID;
import java.io.File;

@SuppressWarnings("unused")
public class CrystalDefense extends JavaPlugin implements CrystalDefenseAPI {
    private FileConfiguration messagesCfg;
    private FileConfiguration wavesCfg;
    private UpgradeManager upgrades;
    private ConfigUtil configUtil;
    private MessageUtil messages;
    private ArenaManager arenas;
    private GameController game;
    private PointService points;
    private WaveManager waves;
    private TickTask tickTask;
    private Economy economy;

    @Override

    public void onEnable() {
        saveDefaultConfig();
        saveResource("messages.yml", false);
        saveResource("waves.yml", false);

        this.configUtil = new ConfigUtil(this);

        File wavesFile = new File(getDataFolder(), "waves.yml");
        this.wavesCfg = YamlConfiguration.loadConfiguration(wavesFile);
        this.waves = new WaveManager(this, wavesCfg);

        this.messagesCfg = YamlConfiguration.loadConfiguration(new File(getDataFolder(), "messages.yml"));
        this.messages = new MessageUtil(messagesCfg);

        double baseHealth = configUtil.getCrystalBaseHealth();
        boolean allowPlayerDamage = configUtil.allowCrystalDamageByPlayer();
        int perKill = configUtil.getPointsPerKill();

        this.arenas = new ArenaManager(baseHealth);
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

        this.tickTask = new TickTask(this, configUtil.getTickInterval());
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
            getLogger().info("PAPI Carregado. Suporte a placeholders melhorado");
        }

        // Expor API via ServicesManager
        getServer().getServicesManager().register(CrystalDefenseAPI.class, this, this, ServicePriority.Normal);

        getLogger().info("CrystalDefense habilitado.");
    }

    @Override
    public void onDisable() {
        if (tickTask != null)
            tickTask.stop();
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
        File wavesFile = new File(getDataFolder(), "waves.yml");

        this.wavesCfg = YamlConfiguration.loadConfiguration(wavesFile);

        this.waves = new WaveManager(this, wavesCfg);

        getLogger().info("[CrystalDefense] waves.yml recarregado!");
    }

    public void saveWaves() {
        File wavesFile = new File(getDataFolder(), "waves.yml");
        try {
            wavesCfg.save(wavesFile);
            getLogger().info("[CrystalDefense] waves.yml salvo!");
        } catch (IOException e) {
            getLogger().warning("[CrystalDefense] Não foi possível salvar waves.yml!");
            e.printStackTrace();
        }
    }

    public void register(Listener... ls) {
        for (Listener l : ls)
            Bukkit.getPluginManager().registerEvents(l, this);
    }

    public Arena findArenaByCrystalEntity(UUID uuid) {
        for (Arena a : arenas.all()) {
            if (a.getCrystalTarget() != null && a.getCrystalTarget().getUniqueId().equals(uuid))
                return a;
            if (a.getCrystal() != null && a.getCrystal().getEntity() != null
                    && a.getCrystal().getEntity().getUniqueId().equals(uuid))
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
    public int getPlayerPoints(Player player) {
        return points.get(player);
    }

    @Override
    public void addPlayerPoints(Player player, int amount) {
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

    public ConfigUtil getCfg() {
        return configUtil;
    }
}
