package net.hypixel.gamemanager.map;

import lombok.Getter;
import lombok.Setter;
import net.ultragrav.asyncworld.schematics.Schematic;
import net.ultragrav.serializer.GravSerializable;
import net.ultragrav.serializer.GravSerializer;
import net.ultragrav.serializer.Meta;
import org.bukkit.Bukkit;
import org.bukkit.World;

/**
 * Contains all data about a specific map
 */
@Setter
public abstract class MapData implements GravSerializable {
    @Getter
    String name;
    @Getter
    Schematic schematic;


    public MapData(String name, Schematic schematic) {
        this.name = name;
        this.schematic = schematic;
    }

    public MapData() {}

    public int getMapSchematicHeight() {
        return schematic.getDimensions().getY();
    }

    @Override
    public void serialize(GravSerializer serializer) {

        //Write the class name
        serializer.writeString(this.getClass().getName());

        //Write the name
        serializer.writeString(name);

        //Serialize schematic
        schematic.serialize(serializer);

        //Save game-specifics to a meta
        Meta meta = new Meta();
        this.save(meta);

        //Serialize game-specifics
        meta.serialize(serializer);
    }

    @SuppressWarnings("unchecked")
    public static <T extends MapData> T deserialize(GravSerializer serializer) {

        //Get the class name
        String clazz = serializer.readString();

        //Instantiate
        T mapData;
        try {
            Class<?> c = Class.forName(clazz);
            mapData = (T) c.newInstance();
        } catch (Exception e) {
            e.printStackTrace();
            Bukkit.getLogger().severe("Could not find MapData class: " + clazz);
            return null;
        }

        //Load main info
        mapData.name = serializer.readString();
        mapData.schematic = new Schematic(serializer);

        //Load game-specific info
        mapData.load(new Meta(serializer));

        return mapData;
    }

    protected abstract void load(Meta meta);
    protected abstract void save(Meta meta);
    protected abstract void init(World world, int mapHeight);
}
