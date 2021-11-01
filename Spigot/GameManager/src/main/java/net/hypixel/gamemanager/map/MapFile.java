package net.hypixel.gamemanager.map;

import lombok.AllArgsConstructor;
import net.hypixel.gamemanager.map.creator.MapDataPoint;
import net.ultragrav.asyncworld.schematics.Schematic;
import net.ultragrav.serializer.GravSerializable;
import net.ultragrav.serializer.GravSerializer;

import java.util.List;

@AllArgsConstructor
public class MapFile implements GravSerializable {
    public String name;
    public Schematic schematic;
    public List<MapDataPoint> dataPoints;

    public MapFile(GravSerializer serializer) {
        this.name = serializer.readString();
        this.schematic = new Schematic(serializer);
        this.dataPoints = serializer.readObject();
    }

    @Override
    public void serialize(GravSerializer serializer) {
        serializer.writeString(name);
        schematic.serialize(serializer);
        serializer.writeObject(dataPoints);
    }
}
