package com.tiger.crystaldefense.wave;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.TreeMap;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.attribute.Attribute;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Monster;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

import com.tiger.crystaldefense.CrystalDefense;
import com.tiger.crystaldefense.model.Arena;

@SuppressWarnings("deprecation")
public class WaveManager {

    private final CrystalDefense plugin;
    private final FileConfiguration backing;
    private final Random random = new Random();
    private final Map<Integer, WaveDefinition> waves = new TreeMap<>();

    private int bossEvery, bossExpReward, bossMoneyReward;
    private String bossName;
    private double bossHealthMultiplier;
    private WaveTask waveTask;
    public WaveManager(CrystalDefense plugin, FileConfiguration wavesConfig) {
        this.plugin = plugin;
        this.backing = wavesConfig;
        load(wavesConfig);
    }

    public void load(FileConfiguration c) {
        waves.clear();

        if (c == null) {
            plugin.getLogger().warning("[CrystalDefense] waves.yml não pôde ser carregado!");
            return;
        }

        ConfigurationSection w = c.getConfigurationSection("waves");
        if (w == null) {
            plugin.getLogger().warning("[CrystalDefense] Nenhuma seção 'waves' encontrada no waves.yml");
            return;
        }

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

            ConfigurationSection mobs = ws.getConfigurationSection("mobs");
            if (mobs != null) {
                for (String mobKey : mobs.getKeys(false)) {
                    EntityType type;
                    try {
                        type = EntityType.valueOf(mobKey.toUpperCase());
                    } catch (IllegalArgumentException ex) {
                        plugin.getLogger().warning("[CrystalDefense] Tipo de mob inválido: " + mobKey);
                        continue;
                    }

                    ConfigurationSection mobSec = mobs.getConfigurationSection(mobKey);
                    if (mobSec == null)
                        continue;

                    int amount = mobSec.getInt("amount", 1);
                    int spawnMin = mobSec.getInt("spawn-min", 1);
                    int spawnMax = mobSec.getInt("spawn-max", 5);
                    double health = mobSec.getDouble("health", 20);
                    double damage = mobSec.getDouble("damage", 2);
                    double helmetChance = mobSec.getDouble("helmet-chance", 0.0);
                    int radius = mobSec.getInt("radius", 5);

                    // Equipment
                    Map<String, String> equipment = new HashMap<>();
                    ConfigurationSection eqSec = mobSec.getConfigurationSection("equipment");
                    if (eqSec != null) {
                        for (String slot : eqSec.getKeys(false)) {
                            String value = eqSec.getString(slot, "NONE");
                            equipment.put(slot.toLowerCase(), value);
                        }
                    }

                    // Effects
                    List<String> effects = mobSec.getStringList("effects");

                    def.vanillaMobs.put(type,
                            new WaveDefinition.MobSpec(amount, health, damage, helmetChance, equipment, effects,
                                    spawnMin, spawnMax, radius));
                }
            }

            // mitico (exemplo de integração com MythicMobs)
            def.mythicMobs = ws.getStringList("mythicmobs");

            // recompensas
            int exp = ws.getInt("rewards.exp", 0);
            int money = ws.getInt("rewards.money", 0);
            int points = ws.getInt("rewards.points", 0);
            def.setRewardPoints(points);
            def.setRewardExp(exp);
            def.setRewardMoney(money);
            waves.put(idx, def);
        }
    }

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

    public void setMob(
            int index,
            EntityType type,
            int amount,
            double health,
            double damage,
            double helmetChance,
            Map<String, String> equipment,
            List<String> effects,
            int spawnMin,
            int spawnMax,
            int radius) {
        createIfAbsent(index);
        WaveDefinition d = waves.get(index);

        // Atualiza em memória
        d.vanillaMobs.put(type,
                new WaveDefinition.MobSpec(amount, health, damage, helmetChance, equipment, effects, spawnMin, spawnMax,
                        radius));

        // Caminho no YAML
        String path = "waves." + index + ".mobs." + type.name().toLowerCase();

        // Salva todas as propriedades no arquivo
        backing.set(path + ".amount", amount);
        backing.set(path + ".health", health);
        backing.set(path + ".damage", damage);
        backing.set(path + ".helmet-chance", helmetChance);
        backing.set(path + ".spawn-min", spawnMin);
        backing.set(path + ".spawn-max", spawnMax);
        backing.set(path + ".radius", radius);

        // equipamento
        if (equipment != null && !equipment.isEmpty()) {
            for (Map.Entry<String, String> e : equipment.entrySet()) {
                backing.set(path + ".equipment." + e.getKey(), e.getValue());
            }
        } else {
            backing.set(path + ".equipment", new HashMap<>()); // vazio
        }

        // efeitos
        backing.set(path + ".effects", effects != null ? effects : new ArrayList<>());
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

        int radius = def.getRadius();
        Random rand = this.random;
        arena.clearSpawnedEntities();

        for (Map.Entry<EntityType, WaveDefinition.MobSpec> entry : def.vanillaMobs.entrySet()) {
            EntityType type = entry.getKey();
            WaveDefinition.MobSpec mob = entry.getValue();

            int groups = mob.getAmount();

            new BukkitRunnable() {
                int spawnedGroups = 0;

                @Override
                public void run() {
                    if (spawnedGroups >= groups) {
                        cancel();
                        return;
                    }
                    int groupSize = mob.getSpawnMin() + rand.nextInt(mob.getSpawnMax() - mob.getSpawnMin() + 1);

                    for (int i = 0; i < groupSize; i++) {
                        double offsetX = (rand.nextDouble() * 2 - 1) * radius;
                        double offsetZ = (rand.nextDouble() * 2 - 1) * radius;

                        Location loc = spawn.clone().add(offsetX, 0, offsetZ);
                        int highestY = loc.getWorld().getHighestBlockYAt(loc);
                        loc.setY(highestY + 1);

                        LivingEntity e = (LivingEntity) spawn.getWorld().spawnEntity(loc, type);

                        var attrMaxHp = e.getAttribute(org.bukkit.attribute.Attribute.GENERIC_MAX_HEALTH);

                        if (attrMaxHp != null) {
                            attrMaxHp.setBaseValue(mob.getHealth());
                            e.setHealth(Math.min(mob.getHealth(), attrMaxHp.getBaseValue()));
                        } else {
                            // fallback se atributo não existir
                            try {
                                e.setHealth(mob.getHealth());
                            } catch (Throwable ignored) {
                            }
                        }

                        var attrDmg = e.getAttribute(org.bukkit.attribute.Attribute.GENERIC_ATTACK_DAMAGE);
                        if (attrDmg != null) {
                            attrDmg.setBaseValue(mob.getDamage());
                        }

                        arena.addSpawnedEntity(e.getUniqueId());

                        if (e instanceof org.bukkit.entity.Monster) {
                            try {
                                Entity target = arena.getOrCreateCrystalTarget();
                                if (target instanceof org.bukkit.entity.LivingEntity livingTarget) {
                                    ((org.bukkit.entity.Monster) e).setTarget(livingTarget);
                                }
                            } catch (Throwable t) {
                                plugin.getLogger().warning("Erro ao setar target do mob para o cristal");
                            }
                        }
                        // ---- EQUIPAMENTO ----
                        EntityEquipment eq = e.getEquipment();
                        if (eq != null) {
                            Map<String, String> items = mob.getEquipment();
                            setEquipment(eq::setHelmet, eq::setHelmetDropChance, items.get("helmet"));
                            setEquipment(eq::setChestplate, eq::setChestplateDropChance, items.get("chestplate"));
                            setEquipment(eq::setLeggings, eq::setLeggingsDropChance, items.get("leggings"));
                            setEquipment(eq::setBoots, eq::setBootsDropChance, items.get("boots"));
                            setEquipment(eq::setItemInMainHand, eq::setItemInMainHandDropChance, items.get("weapon"));
                            setEquipment(eq::setItemInOffHand, eq::setItemInOffHandDropChance, items.get("offhand"));
                        }

                        // ---- EFEITOS ----
                        for (String effStr : mob.getEffects()) {
                            String[] parts = effStr.split(":");
                            try {
                                PotionEffectType typeEff = PotionEffectType.getByName(parts[0].toUpperCase());
                                int amplifier = parts.length > 1 ? Integer.parseInt(parts[1]) - 1 : 0;
                                int duration = parts.length > 2 ? Integer.parseInt(parts[2]) * 20 : 600;

                                if (typeEff != null) {
                                    e.addPotionEffect(new PotionEffect(typeEff, duration, amplifier));
                                }
                            } catch (Exception ignored) {
                            }
                        }
                    }
                    spawnedGroups++;
                }
            }.runTaskTimer(plugin, 0L, 40L);
        }
        new BukkitRunnable() {
            @Override
            public void run() {

                arena.cleanupSpawnedEntities();

                if (arena.getSpawnedEntities().isEmpty()) {
                    cancel();
                    waveTask.rewardWave(arena, waveIndex);
                    spawnWave(arena, waveIndex + 1);
                }
            }
        }.runTaskTimer(plugin, 100L, 100L);
    }

    // MARK: ==== Utilities ====

    private void setEquipment(java.util.function.Consumer<ItemStack> setter,
            java.util.function.Consumer<Float> dropSetter,
            String materialName) {
        if (materialName == null)
            return;
        materialName = materialName.toUpperCase();

        if (materialName.equals("NONE")) {
            setter.accept(null); // sem item
            dropSetter.accept(0f);
            return;
        }

        try {
            Material mat = Material.valueOf(materialName);
            setter.accept(new ItemStack(mat));
            dropSetter.accept(0f);
        } catch (IllegalArgumentException ex) {
            plugin.getLogger().warning("[CrystalDefense] Material inválido: " + materialName);
        }
    }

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

    public WaveDefinition getWave(int index) {
        return waves.get(index);
    }

    public int getMaxWaveIndex() {
        return waves.isEmpty() ? 0 : Collections.max(waves.keySet());
    }

    public Collection<WaveDefinition> all() {
        return waves.values();
    }

}
