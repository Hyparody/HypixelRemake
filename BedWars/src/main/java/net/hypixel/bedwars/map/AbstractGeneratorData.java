package net.hypixel.bedwars.map;

import net.hypixel.gamemanager.map.MapDataPoint;
import net.ultragrav.serializer.GravSerializable;
import org.bukkit.Location;

public abstract class AbstractGeneratorData implements GravSerializable {
    protected Location location;

    public Location getLocation() {
        return this.location;
    }
}
