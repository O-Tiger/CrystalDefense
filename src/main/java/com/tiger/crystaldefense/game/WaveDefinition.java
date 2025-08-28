package com.tiger.crystaldefense.game;

import org.bukkit.entity.EntityType;

/**
 * Representa a definição de uma wave (onda de mobs).
 */
public class WaveDefinition {
    private final EntityType mobType;
    private final int amount;
    private final int delayTicks;

    // Construtor vazio (default), caso o WaveManager precise
    public WaveDefinition() {
        this.mobType = EntityType.ZOMBIE;
        this.amount = 1;
        this.delayTicks = 20;
    }

    // Construtor completo
    public WaveDefinition(EntityType mobType, int amount, int delayTicks) {
        this.mobType = mobType;
        this.amount = amount;
        this.delayTicks = delayTicks;
    }

    public EntityType getMobType() {
        return mobType;
    }

    public int getAmount() {
        return amount;
    }

    public int getDelayTicks() {
        return delayTicks;
    }
}
