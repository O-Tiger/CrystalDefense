package com.tiger.crystaldefense.game;

import com.tiger.crystaldefense.model.Arena;
import com.tiger.crystaldefense.points.PointService;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

public class UpgradeManager {
    private final Plugin plugin;
    private final PointService points;

    public UpgradeManager(Plugin plugin, PointService points) {
        this.plugin = plugin;
        this.points = points;
    }

    public boolean buyCrystalHealth(Player p, Arena arena) {
        int cost = plugin.getConfig().getInt("upgrades.crystal_health.base_cost", 20);
        if (points.get(p) < cost)
            return false;
        points.set(p, points.get(p) - cost);

        double step = plugin.getConfig().getDouble("upgrades.crystal_health.step_percent", 20) / 100.0;
        double add = arena.getCrystalMaxHealth() * step;
        double newMax = arena.getCrystalMaxHealth() + add;
        // aumenta o máximo e cura na mesma proporção
        double ratio = arena.getCrystalHealth() / arena.getCrystalMaxHealth();
        arena.setCrystalMaxHealth(newMax);
        arena.setCrystalHealth(ratio * newMax);
        return true;
    }

    public boolean buyCrystalDefense(Player p) {
        int cost = plugin.getConfig().getInt("upgrades.crystal_defense.base_cost", 25);
        if (points.get(p) < cost)
            return false;
        points.set(p, points.get(p) - cost);
        // aqui você poderia persistir um buff de redução de dano em um Map<UUID,
        // Double>
        // por simplicidade, use Placeholder/ActionBar para feedback. A lógica concreta
        // pode ser aplicada no CombatListener.
        return true;
    }

    public boolean buyPlayerAttackBuff(Player p) {
        int cost = plugin.getConfig().getInt("upgrades.player_attack_buff.base_cost", 30);
        if (points.get(p) < cost)
            return false;
        points.set(p, points.get(p) - cost);
        double pct = plugin.getConfig().getDouble("upgrades.player_attack_buff.damage_percent", 20) / 100.0;
        int dur = plugin.getConfig().getInt("upgrades.player_attack_buff.duration_seconds", 60);
        // atributo genérico de dano
        var attr = p.getAttribute(org.bukkit.attribute.Attribute.GENERIC_ATTACK_DAMAGE);
        if (attr == null)
            return false;
        double base = attr.getBaseValue();
        attr.setBaseValue(base * (1.0 + pct));
        p.sendMessage("§aBuff de ataque aplicado por " + dur + "s.");
        plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            attr.setBaseValue(base);
            p.sendMessage("§eSeu buff de ataque terminou.");
        }, dur * 20L);
        return true;
    }
}
