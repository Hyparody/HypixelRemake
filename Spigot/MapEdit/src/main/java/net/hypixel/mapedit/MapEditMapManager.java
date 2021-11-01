package net.hypixel.mapedit;

import net.hypixel.gamemanager.map.MapFile;
import net.hypixel.gamemanager.map.MapManager;
import net.hypixel.gamemanager.map.creator.MapParser;
import net.hypixel.mapedit.map.MapEditMapData;

public class MapEditMapManager extends MapManager<MapEditMapData> {
    public MapEditMapManager(MapParser<MapEditMapData> parser, MapFile rawData) {
        super(parser, rawData);
    }
}
