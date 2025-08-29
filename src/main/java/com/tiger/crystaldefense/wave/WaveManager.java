package com.tiger.crystaldefense.wave;

import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.attribute.Attribute;

import com.tiger.crystaldefense.CrystalDefense;
import com.tiger.crystaldefense.model.Arena;

import java.util.*;

public class WaveManager {
    private final FileConfiguration backing;
    private final Map<Integer, WaveDefinition> waves = new TreeMap<>();

    private int bossEvery;
    private String bossName;
    private double bossHealthMultiplier;
    private int bossExpReward;
    private int bossMoneyReward;
    private final CrystalDefense plugin;

    public WaveManager(CrystalDefense plugin, FileConfiguration wavesConfig) {
        this.plugin = plugin;
        this.backing = wavesConfig;
        load(wavesConfig);
    }

    public void load(FileConfiguration c) {
        waves.clear();

        ConfigurationSection w = c.getConfigurationSection("waves");
        if (w == null)
            return;

        for (String key : w.getKeys(false)) {
            if (key.equalsIgnoreCase("boss-wave")) {
                ConfigurationSection bossSec = w.getConfigurationSection(key);
                if (bossSec != null) {
                    bossEvery = bossSec.getInt("every", 5);
                    bossName = bossSec.getString("boss", "zombieboss");
                    bossHealthMultiplier = bossSec.getDouble("health-multiplier", 3.0);
                    bossExpReward = bossSec.getInt("rewards.exp", 500);
                    bossMoneyReward = bossSec.getInt("rewards.money", 300);
                }
                continue;
            }

            int idx;
            try {
                idx = Integer.parseInt(key);
            } catch (NumberFormatException e) {
                continue;
            }

            WaveDefinition def = new WaveDefinition();
            def.setIndex(idx);

            ConfigurationSection ws = w.getConfigurationSection(key);
            if (ws == null)
                continue;

            // carregar mobs vanilla
            ConfigurationSection mobs = ws.getConfigurationSection("mobs");
            if (mobs != null) {
                for (String et : mobs.getKeys(false)) {
                    EntityType type = EntityType.valueOf(et.toUpperCase());
                    int amount = mobs.getInt(et + ".amount", 1);
                    double health = mobs.getDouble(et + ".health", 20);
                    double damage = mobs.getDouble(et + ".damage", 2);
                    def.vanillaMobs.put(type, new WaveDefinition.MobSpec(amount, health, damage));
                }
            }

            // mitico (exemplo de integração com MythicMobs)
            def.mythicMobs = ws.getStringList("mythicmobs");

            // recompensas
            int exp = ws.getInt("rewards.exp", 0);
            int money = ws.getInt("rewards.money", 0);

            def.setRewardExp(exp);
            def.setRewardMoney(money);

            waves.put(idx, def);
        }
    }

    public WaveDefinition getWave(int index) {
        return waves.get(index);
    }

    public int getMaxWaveIndex() {
        return waves.isEmpty() ? 0 : Collections.max(waves.keySet());
    }

    public Collection<WaveDefinition> all() {
        return waves.values();
    }

    // ========= Mutação =========
    public void createIfAbsent(int index) {
        waves.computeIfAbsent(index, i -> {
            WaveDefinition d = new WaveDefinition();
            d.setIndex(i);
            return d;
        });
        if (backing.getConfigurationSection("waves." + index) == null) {
            backing.createSection("waves." + index + ".mobs");
            backing.set("waves." + index + ".rewards.exp", 0);
            backing.set("waves." + index + ".rewards.money", 0);
        }
    }

    public void setMob(int index, EntityType type, int amount, double hp, double dmg) {
        createIfAbsent(index);
        WaveDefinition d = waves.get(index);
        d.vanillaMobs.put(type, new WaveDefinition.MobSpec(amount, hp, dmg));

        String path = "waves." + index + ".mobs." + type.name().toLowerCase();
        backing.set(path + ".amount", amount);
        backing.set(path + ".health", hp);
        backing.set(path + ".damage", dmg);
    }

    public void removeMob(int index, EntityType type) {
        WaveDefinition d = waves.get(index);
        if (d == null)
            return;
        d.vanillaMobs.remove(type);
        String path = "waves." + index + ".mobs." + type.name().toLowerCase();
        backing.set(path, null);
    }

    public void setRewardPoints(int index, int points) {
        createIfAbsent(index);
        backing.set("waves." + index + ".rewards.points", points);
    }

    public void spawnWave(Arena arena, int waveIndex) {
    WaveDefinition def = waves.get(waveIndex);
    if (def == null)
        return;

    Location spawn = arena.getSpawn();
    if (spawn == null) {
         plugin.getMessages().broadcast("no-spawn-set", "%arena%", arena.getId());
        return;
    }

    Random random = new Random();
    int radius = 5; // raio em blocos ao redor do spawn

    for (Map.Entry<EntityType, WaveDefinition.MobSpec> entry : def.vanillaMobs.entrySet()) {
        EntityType type = entry.getKey();
        WaveDefinition.MobSpec mob = entry.getValue();

        for (int i = 0; i < mob.getAmount(); i++) {
            double offsetX = (random.nextDouble() * 2 - 1) * radius;
            double offsetZ = (random.nextDouble() * 2 - 1) * radius;

            Location loc = spawn.clone().add(offsetX, 0, offsetZ);

            // Ajusta Y para o bloco mais alto do mundo naquela posição
            int highestY = loc.getWorld().getHighestBlockYAt(loc);
            loc.setY(highestY + 1); // +1 para o mob nascer em cima do bloco

            LivingEntity e = (LivingEntity) spawn.getWorld().spawnEntity(loc, type);
            e.getAttribute(Attribute.GENERIC_MAX_HEALTH).setBaseValue(mob.getHealth());
            e.setHealth(mob.getHealth());
            e.getAttribute(Attribute.GENERIC_ATTACK_DAMAGE).setBaseValue(mob.getDamage());
        }
    }
}


    // ===== Boss Wave =====
    public boolean isBossWave(int wave) {
        return bossEvery > 0 && wave % bossEvery == 0;
    }

    public String getBossName() {
        return bossName;
    }

    public double getBossHealthMultiplier() {
        return bossHealthMultiplier;
    }

    public int getBossExpReward() {
        return bossExpReward;
    }

    public int getBossMoneyReward() {
        return bossMoneyReward;
    }

    public FileConfiguration getBacking() {
        return backing;
    }
}
