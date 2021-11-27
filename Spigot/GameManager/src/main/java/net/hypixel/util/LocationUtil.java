package net.hypixel.util;

import org.bukkit.Location;

public class LocationUtil {
    public static boolean blockEquals(Location loc1, Location loc2) {
        return loc1.getBlockX() == loc2.getBlockX()
                && loc1.getBlockY() == loc2.getBlockY()
                && loc1.getBlockZ() == loc2.getBlockZ();
    }

    public static Location face(Location origin, Location destination) {
        if (origin == null) return null;
        double dx = destination.getX() - origin.getX();
        double dy = destination.getY() - origin.getY();
        double dz = destination.getZ() - origin.getZ();
        double len = Math.sqrt(dx*dx + dy*dy + dz*dz);

        double yaw = -Math.atan2(dx, dz) + Math.PI;
        double pitch = -Math.asin(dy / len);

        Location ret = origin.clone();
        ret.setYaw((float) (yaw * 57.29577951308232));
        ret.setPitch((float) (pitch * 57.29577951308232));
        return ret;
    }

    public static Location faceYaw(Location origin, Location destination) {
        if (origin == null) return null;
        double dx = destination.getX() - origin.getX();
        double dy = destination.getY() - origin.getY();
        double dz = destination.getZ() - origin.getZ();
        double len = Math.sqrt(dx*dx + dy*dy + dz*dz);

        double yaw = -Math.atan2(dx, dz) + Math.PI;

        Location ret = origin.clone();
        ret.setYaw((float) (yaw * 57.29577951308232));
        return ret;
    }
}
