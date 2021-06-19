package net.hypixel.util.serialization;

import net.ultragrav.serializer.GravSerializer;
import org.bukkit.Location;
import org.bukkit.World;

public class SerializationUtils {
    public static void serializeLocation(GravSerializer serializer, Location location) {
        serializer.writeDouble(location.getX());
        serializer.writeDouble(location.getY());
        serializer.writeDouble(location.getZ());
    }

    public static Location deserializeLocation(GravSerializer serializer, World world) {
        return new Location(world, serializer.readDouble(), serializer.readDouble(), serializer.readDouble());
    }
    public static Location deserializeLocation(GravSerializer serializer) {
        return deserializeLocation(serializer, null);
    }
}
