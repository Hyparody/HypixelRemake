package net.hypixel.gamemanager.map.creator;

import org.bukkit.Location;
import org.bukkit.World;

public class MapUtil {
    public static void initLocation(Location loc, World world, int mapHeight) {
        if (loc == null) return;

        loc.setWorld(world);
        loc.add(0, mapHeight, 0);
    }
}
