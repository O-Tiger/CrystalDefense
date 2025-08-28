package com.tiger.crystaldefense.wave;

import org.bukkit.entity.EntityType;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class WaveDefinition {
    private int index;

    // mobs vanilla (tipo -> especificação)
    public Map<EntityType, MobSpec> vanillaMobs = new HashMap<>();

    // nomes de mobs do MythicMobs
    public List<String> mythicMobs;

    public int getIndex() {
        return index;
    }

    public void setIndex(int index) {
        this.index = index;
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

    // Classe interna para especificar mob
    public static class MobSpec {
        private final int amount;
        private final double health;
        private final double damage;

        public MobSpec(int amount, double health, double damage) {
            this.amount = amount;
            this.health = health;
            this.damage = damage;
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
    }

    public int rewardExp;
    public int rewardMoney;
}
