package com.tiger.crystaldefense;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Player;
import org.bukkit.entity.Villager;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.ServicePriority;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.NamespacedKey;
import org.bukkit.persistence.PersistentDataType;

import com.tiger.crystaldefense.api.CrystalDefenseAPI;
import com.tiger.crystaldefense.arena.ArenaManager;
import com.tiger.crystaldefense.commands.CrystalCommand;
import com.tiger.crystaldefense.game.GameController;
/* import com.tiger.crystaldefense.game.UpgradeManager; */
import com.tiger.crystaldefense.gui.ArenaSelectGUI;
import com.tiger.crystaldefense.gui.GUIManager;
import com.tiger.crystaldefense.hud.HUDTask;
import com.tiger.crystaldefense.listeners.CrystalBreakListener;
import com.tiger.crystaldefense.listeners.MobTargetListener;
import com.tiger.crystaldefense.listeners.ModeGuiListener;
import com.tiger.crystaldefense.listeners.PlayerJoinListener;
import com.tiger.crystaldefense.listeners.PlayerKillListener;
import com.tiger.crystaldefense.listeners.PvPListener;
import com.tiger.crystaldefense.model.Arena;
import com.tiger.crystaldefense.placeholders.CrystalExpansion;
import com.tiger.crystaldefense.points.PointService;
import com.tiger.crystaldefense.utils.ConfigUtil;
import com.tiger.crystaldefense.utils.MessageUtil;
import com.tiger.crystaldefense.wave.WaveManager;
import com.tiger.crystaldefense.wave.WaveTask;
import net.milkbowl.vault.economy.Economy;

@SuppressWarnings("unused")
public class CrystalDefense extends JavaPlugin implements CrystalDefenseAPI {
    private FileConfiguration messagesCfg;
    private YamlConfiguration wavesCfg;
/*     private UpgradeManager upgrades; */
    private ConfigUtil configUtil;
    private MessageUtil messages;
    private ArenaManager arenas;
    private GameController game;
    private PointService points;
    private WaveManager waves;
    private TickTask tickTask;
    private Economy economy;
    private GUIManager guiManager;
    private ArenaSelectGUI arenaSelectGUI;
    private WaveTask waveTask;

    // MARK: onEnable()
    @Override
    public void onEnable() {
        saveDefaultConfig();
        saveResource("messages.yml", false);
        saveResource("waves.yml", false);

        this.configUtil = new ConfigUtil(this);

        File wavesFile = new File(getDataFolder(), "waves.yml");
        this.wavesCfg = YamlConfiguration.loadConfiguration(wavesFile);
        this.waves = new WaveManager(this, wavesCfg);
        this.guiManager = new GUIManager(this);
        this.messagesCfg = YamlConfiguration.loadConfiguration(new File(getDataFolder(), "messages.yml"));
        this.messages = new MessageUtil(this, messagesCfg);

        double baseHealth = configUtil.getCrystalBaseHealth();
        boolean allowPlayerDamage = configUtil.allowCrystalDamageByPlayer();
        int perKill = configUtil.getPointsPerKill();

        this.arenas = new ArenaManager(this, baseHealth);
        this.game = new GameController(this);
        this.points = new PointService(this);
    /*     this.upgrades = new UpgradeManager(this, points); */
        this.guiManager = new GUIManager(this);
        this.arenaSelectGUI = new ArenaSelectGUI(this);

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

        Bukkit.getPluginManager().registerEvents(guiManager, this);
        Bukkit.getPluginManager().registerEvents(arenaSelectGUI, this);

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

    // MARK: onDisable
    @Override
    public void onDisable() {
        points.save();
        if (tickTask != null)
            tickTask.stop();
        getLogger().info("CrystalDefense desabilitado.");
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
            // verifica o Villager alvo (crystalTarget)
            if (a.getCrystalTarget() != null) {
                Entity target = a.getCrystalTarget();
                if (target.isValid() && target.getUniqueId().equals(uuid)) {
                    return a;
                }
            }
            // verifica se há Crystal com Villager (caso ainda use a classe Crystal)
            if (a.getCrystal() != null && a.getCrystal().getDisplayStand() != null) {
                Entity crystalEntity = a.getCrystal().getDisplayStand();
                if (crystalEntity instanceof Villager && crystalEntity.getUniqueId().equals(uuid)) {
                    return a;
                }
            }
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

    public ArenaManager getArenas() {
        return arenas;
    }

    public WaveManager getWaves() {
        return waves;
    }

    public GameController getGame() {
        return game;
    }

/*     public UpgradeManager getUpgrades() {
        return upgrades;
    } */

    public PointService getPoints() {
        return points;
    }

    public Economy getEconomy() {
        return economy;
    }

    public GUIManager getGuiManager() {
        return guiManager;
    }

    public ArenaSelectGUI getArenaSelectGUI() {
        return arenaSelectGUI;
    }

    public WaveTask getWaveTask() {
        return waveTask;
    }

}
