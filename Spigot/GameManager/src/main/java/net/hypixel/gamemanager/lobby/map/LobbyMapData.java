package net.hypixel.gamemanager.lobby.map;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import net.hypixel.gamemanager.map.MapData;
import net.hypixel.gamemanager.map.creator.MapUtil;
import net.hypixel.util.LocationUtil;
import net.hypixel.util.collections.pairs.Pair;
import net.hypixel.util.serialization.SerializationUtils;
import net.ultragrav.serializer.GravSerializer;
import net.ultragrav.serializer.Meta;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.BlockFace;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class LobbyMapData extends MapData {
    public Location spawn;
    public Location statsNPC;
    public Location deliveryMan;
    public Location questMaster;
    public List<Pair<Location, BlockFace>> mysteryBoxes = new ArrayList<>();

    @Override
    protected void init(World world, int mapHeight) {
        MapUtil.initLocation(this.spawn, world, mapHeight);

        MapUtil.initLocation(this.statsNPC, world, mapHeight);
        this.statsNPC = LocationUtil.faceYaw(this.statsNPC, this.spawn);

        MapUtil.initLocation(this.deliveryMan, world, mapHeight);
        this.deliveryMan = LocationUtil.faceYaw(this.deliveryMan, this.spawn);

        MapUtil.initLocation(this.questMaster, world, mapHeight);
        this.questMaster = LocationUtil.faceYaw(this.questMaster, this.spawn);

        mysteryBoxes.forEach(loc -> MapUtil.initLocation(loc.getLeft(), world, mapHeight));
    }
}
