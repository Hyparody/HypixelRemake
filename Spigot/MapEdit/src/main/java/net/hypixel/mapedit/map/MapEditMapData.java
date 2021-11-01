package net.hypixel.mapedit.map;

import net.hypixel.gamemanager.map.MapData;
import net.hypixel.gamemanager.map.creator.MapDataPoint;
import org.bukkit.World;

import java.util.ArrayList;
import java.util.List;

public class MapEditMapData extends MapData {
    public List<MapDataPoint> dataPoints = new ArrayList<>();

    @Override
    protected void init(World world, int mapHeight) {

    }
}
