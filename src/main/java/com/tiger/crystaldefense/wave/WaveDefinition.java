package com.tiger.crystaldefense.wave;

import org.bukkit.entity.EntityType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class WaveDefinition {
    private int index;
    public Map<EntityType, MobSpec> vanillaMobs = new HashMap<>();
    public List<String> mythicMobs;
    public int rewardExp, rewardMoney, rewardPoints;
    private int radius = 5;

    public int getIndex() {
        return index;
    }

    public void setIndex(int index) {
        this.index = index;
    }

    public int getRadius() {
        return radius;
    }

    public void setRadius(int radius) {
        this.radius = radius;
    }

    public int getRewardExp() {
        return rewardExp;
    }

    public void setRewardExp(int rewardExp) {
        this.rewardExp = rewardExp;
    }

    public int getRewardMoney() {
        return rewardMoney;
    }

    public void setRewardMoney(int rewardMoney) {
        this.rewardMoney = rewardMoney;
    }

    public int getRewardPoints() {
        return rewardPoints;
    }

    public void setRewardPoints(int rewardPoints) {
        this.rewardPoints = rewardPoints;
    }

    public static class MobSpec {
        private final int amount, spawnMin, spawnMax, radius;
        private final double health, damage, helmetChance;

        private final Map<String, String> equipment;
        private final List<String> effects;

        public MobSpec(int amount, double health, double damage,
                double helmetChance,
                Map<String, String> equipment,
                List<String> effects, int spawnMin, int spawnMax, int radius) {
            this.amount = amount;
            this.health = health;
            this.damage = damage;
            this.spawnMin = spawnMin;
            this.spawnMax = spawnMax;
            this.radius = radius;
            this.helmetChance = helmetChance;
            this.equipment = equipment != null ? equipment : new HashMap<>();
            this.effects = effects != null ? effects : new ArrayList<>();
        }

        public int getAmount() {
            return amount;
        }

        public double getHealth() {
            return health;
        }

        public double getDamage() {
            return damage;
        }

        public double getHelmetChance() {
            return helmetChance;
        }

        public Map<String, String> getEquipment() {
            return equipment;
        }

        public List<String> getEffects() {
            return effects;
        }

        public int getSpawnMin() {
            return spawnMin;
        }

        public int getSpawnMax() {
            return spawnMax;
        }

        public int getRadius() {
            return radius;
        }
    }
}
