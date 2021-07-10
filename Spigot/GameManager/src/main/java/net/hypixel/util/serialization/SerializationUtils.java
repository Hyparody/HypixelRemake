package net.hypixel.util.serialization;

import net.ultragrav.serializer.GravSerializer;
import org.bukkit.Location;
import org.bukkit.World;

import java.util.ArrayList;
import java.util.List;

public class SerializationUtils {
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

    public static Location deserializeLocation(GravSerializer serializer, World world) {
        if (serializer.readByte() == 0) return null;
        return new Location(world, serializer.readDouble(), serializer.readDouble(), serializer.readDouble(), serializer.readFloat(), serializer.readFloat());
    }
    public static Location deserializeLocation(GravSerializer serializer) {
        return deserializeLocation(serializer, null);
    }

    public static void serializeLocationList(GravSerializer ser, List<Location> locs) {
        ser.writeInt(locs.size());
        for (Location loc : locs) {
            serializeLocation(ser, loc);
        }
    }
    public static List<Location> deserializeLocationList(GravSerializer ser) {
        int len = ser.readInt();
        List<Location> ret = new ArrayList<>(len);
        for (int i = 0; i < len; i ++) {
            ret.add(deserializeLocation(ser));
        }
        return ret;
    }
}
