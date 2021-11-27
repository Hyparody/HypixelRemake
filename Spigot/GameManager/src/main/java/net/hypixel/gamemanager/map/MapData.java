package net.hypixel.gamemanager.map;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import net.ultragrav.asyncworld.schematics.Schematic;
import net.ultragrav.serializer.GravSerializable;
import net.ultragrav.serializer.GravSerializer;
import net.ultragrav.serializer.Meta;
import net.ultragrav.serializer.MetaSerializable;
import org.bukkit.Bukkit;
import org.bukkit.World;

import java.lang.reflect.Parameter;

/**
 * Contains all data about a specific map
 */
@Setter
@NoArgsConstructor
public abstract class MapData {
    @Getter
    String name;
    @Getter
    Schematic schematic;

    public MapData(String name, Schematic schematic) {
        this.name = name;
        this.schematic = schematic;
    }

    public MapData(String name) {
        this.name = name;
    }

    @SuppressWarnings("unchecked")
    public static <M extends MapData> M deserialize(GravSerializer ser) {
        String className = ser.readString();
        Class<?> clazz;
        try {
            clazz = Class.forName(className);
        } catch(Exception e) {
            e.printStackTrace();
            return null;
        }

        Class<? extends MapData> subClazz = clazz.asSubclass(MapData.class);

        Meta meta = new Meta(ser);
        try {
            return (M) subClazz.getConstructor(Meta.class).newInstance(meta);
        } catch(Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public int getMapSchematicHeight() {
        return schematic.getDimensions().getY();
    }

    protected abstract void init(World world, int mapHeight);
}
