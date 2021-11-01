package net.hypixel.mapedit.map;

import net.hypixel.gamemanager.map.creator.MapDataPoint;
import net.hypixel.gamemanager.map.creator.MapParser;

public class MapEditMapParser extends MapParser<MapEditMapData> {
    public MapEditMapParser() {
        super(new MapEditMapData());
    }

    @Override
    public void handle(MapDataPoint dataPoint) {
        getMapData().dataPoints.add(dataPoint);
    }
}
