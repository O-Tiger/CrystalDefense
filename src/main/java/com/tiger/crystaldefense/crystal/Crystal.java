package com.tiger.crystaldefense.crystal;

import org.bukkit.Location;

public class Crystal {
    private Location location;

    public Crystal(Location location) {
        this.location = location;
    }

    public Location getLocation() {
        return location;
    }

    public void setLocation(Location location) {
        this.location = location;
    }
}
