package net.hypixel.gamemanager.map.creator;

import lombok.Getter;
import net.hypixel.gamemanager.map.MapData;
import net.ultragrav.asyncworld.schematics.Schematic;

/**
 * Parses a schematic into a MapData by using the
 * GameMode-specific implementation of handle
 *
 * @param <M> Type of MapData
 */
@Getter
public abstract class MapParser<M extends MapData> {
    private final M mapData;

    public MapParser(M mapData) {
        this.mapData = mapData;
    }

    /**
     * Load a schematic into the map data
     *
     * @param schem Schematic
     * @return Resulting MapData
     */
    public M handle(Schematic schem) {
        return handle(new MapCreator(schem));
    }

    /**
     * Similar to {@link MapParser#handle(Schematic) handle(Schematic)}, but uses a preexisting MapCreator instead
     * of initializing a new one
     *
     * @param creator MapCreator
     * @return Resulting MapData
     */
    public M handle(MapCreator creator) {
        return creator.toMapData((schem, points) -> {
            this.mapData.setSchematic(schem);
            points.forEach(this::preHandle);
            points.forEach(this::handle);
            return this.mapData;
        });
    }

    /**
     * Called on all points before handle
     * Use this if some data is required for other points
     *
     * @param dataPoint Data point
     */
    public void preHandle(MapDataPoint dataPoint) {
    }

    /**
     * Handle a data point
     * Implementation should use the first line to figure
     * out what type of data point it is, and then use the
     * data to add it to the MapData
     * <p>
     * Invalid data points can be ignored, and are still removed
     * from the schematic
     *
     * @param dataPoint Data point
     */
    public abstract void handle(MapDataPoint dataPoint);
}
