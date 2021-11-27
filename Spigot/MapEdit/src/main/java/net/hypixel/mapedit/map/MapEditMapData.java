package net.hypixel.mapedit.map;

import net.hypixel.gamemanager.map.MapData;
import net.hypixel.gamemanager.map.creator.MapDataPoint;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.Sign;

import java.util.ArrayList;
import java.util.List;

public class MapEditMapData extends MapData {
    public List<MapDataPoint> dataPoints = new ArrayList<>();

    @Override
    protected void init(World world, int mapHeight) {
        for (MapDataPoint point : dataPoints) {
            Location loc = point.getBukkitLocation();
            loc.setWorld(world);
            loc.add(0, mapHeight, 0);
            world.getBlockAt(loc).setType(Material.SPONGE);
            Block sign = world.getBlockAt(loc).getRelative(BlockFace.UP);
            sign.setType(Material.SIGN_POST);
            sign.setData((byte) point.direction);
            Sign signData = (Sign) sign.getState();
            signData.setLine(0, point.lines[0]);
            signData.setLine(1, point.lines[1]);
            signData.setLine(2, point.lines[2]);
            signData.setLine(3, point.lines[3]);
            signData.update();
        }
    }
}
