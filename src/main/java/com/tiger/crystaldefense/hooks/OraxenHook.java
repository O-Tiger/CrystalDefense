package com.tiger.crystaldefense.hooks;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.ArmorStand;
import org.bukkit.inventory.ItemStack;

public class OraxenHook {
    private final boolean enabled;
    public OraxenHook() { enabled = Bukkit.getPluginManager().isPluginEnabled("Oraxen"); }
    public boolean isEnabled() { return enabled; }

    public ArmorStand spawnOraxenDisplay(Location loc, String oraxenItemId) {
        if (!enabled) return null;
        try {
            // Usa a API do Oraxen para obter o item
            Class<?> oraxenItems = Class.forName("io.th0rgal.oraxen.items.OraxenItems");
            Object oitem = oraxenItems.getMethod("getItemById", String.class).invoke(null, oraxenItemId);
            if (oitem == null) return null;
            ItemStack stack = (ItemStack) oitem.getClass().getMethod("build").invoke(oitem);

            ArmorStand as = loc.getWorld().spawn(loc.clone().add(0.5, -1.0, 0.5), ArmorStand.class, a -> {
                a.setInvisible(true);
                a.setMarker(true);
                a.setGravity(false);
                a.setInvulnerable(true);
                a.getEquipment().setHelmet(stack);
            });
            return as;
        } catch (Throwable ignored) { return null; }
    }
}
