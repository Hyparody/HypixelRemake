package net.hypixel.gamemanager.map.creator;

import lombok.Getter;
import net.hypixel.gamemanager.map.MapData;
import net.ultragrav.asyncworld.schematics.Schematic;

@Getter
public abstract class MapParser<M extends MapData> {
    private final M mapData;

    public MapParser(M mapData) {
        this.mapData = mapData;
    }

    public M handle(Schematic schem) {
        return handle(new MapCreator(schem));
    }

    public M handle(MapCreator creator) {
        return creator.toMapData((schem, points) -> {
            this.mapData.setSchematic(schem);
            points.forEach(this::preHandle);
            points.forEach(this::handle);
            return this.mapData;
        });
    }

    public void preHandle(MapDataPoint dataPoint) {}
    public abstract void handle(MapDataPoint dataPoint);
}
