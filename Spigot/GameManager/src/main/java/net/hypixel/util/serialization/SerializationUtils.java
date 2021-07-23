package net.hypixel.util.serialization;

import net.ultragrav.serializer.GravSerializer;
import org.bukkit.Location;
import org.bukkit.World;

import java.util.ArrayList;
import java.util.List;

public class SerializationUtils {
    /**
     * Write a location to a serializer
     *
     * @param serializer Serializer
     * @param location   Location
     */
    public static void serializeLocation(GravSerializer serializer, Location location) {
        if (location == null) {
            serializer.writeByte((byte) 0);
            return;
        }
        serializer.writeByte((byte) 1);
        serializer.writeDouble(location.getX());
        serializer.writeDouble(location.getY());
        serializer.writeDouble(location.getZ());
        serializer.writeFloat(location.getYaw());
        serializer.writeFloat(location.getPitch());
    }

    /**
     * Read a location from a serializer
     *
     * @param serializer Serializer
     * @param world      World (optional, use null for no world)
     * @return Location
     */
    public static Location deserializeLocation(GravSerializer serializer, World world) {
        if (serializer.readByte() == 0) return null;
        return new Location(world, serializer.readDouble(), serializer.readDouble(), serializer.readDouble(), serializer.readFloat(), serializer.readFloat());
    }

    /**
     * Deserialize a location without a world.
     * This is equivalent to calling {@link SerializationUtils#deserializeLocation(GravSerializer, World) deserializeLocation(serializer, null)}
     *
     * @param serializer Serializer
     * @return Location
     */
    public static Location deserializeLocation(GravSerializer serializer) {
        return deserializeLocation(serializer, null);
    }

    /**
     * Write a list of locations to the serializer
     *
     * @param ser  Serializer
     * @param locs List of locations
     */
    public static void serializeLocationList(GravSerializer ser, List<Location> locs) {
        ser.writeInt(locs.size());
        for (Location loc : locs) {
            serializeLocation(ser, loc);
        }
    }

    /**
     * Read a list of locations from the serializer
     *
     * @param ser Serializer
     * @return List of locations
     */
    public static List<Location> deserializeLocationList(GravSerializer ser) {
        int len = ser.readInt();
        List<Location> ret = new ArrayList<>(len);
        for (int i = 0; i < len; i++) {
            ret.add(deserializeLocation(ser));
        }
        return ret;
    }
}
