package net.hypixel.gamemanager.lobby.map;

import lombok.Getter;
import lombok.Setter;
import net.hypixel.gamemanager.map.MapData;
import net.hypixel.gamemanager.map.creator.MapUtil;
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
public class LobbyMapData extends MapData {
    public Location spawn;
    public Location statsNPC;
    public Location deliveryMan;
    public Location questMaster;
    public List<Pair<Location, BlockFace>> mysteryBoxes = new ArrayList<>(); // TODO: Facing direction

    public LobbyMapData(String name) {
        super(name, null);
    }

    public LobbyMapData(Meta meta) {
        super(meta);

        this.spawn = meta.get("spawn");
        this.statsNPC = meta.get("statsNPC");
        this.deliveryMan = meta.get("deliveryMan");
        this.questMaster = meta.get("questMaster");
        this.mysteryBoxes = meta.get("mysteryBoxes");
    }

    public Meta serialize() {
        Meta meta = super.serialize();

        meta.set("spawn", spawn);
        meta.set("statsNPC", statsNPC);
        meta.set("deliveryMan", deliveryMan);
        meta.set("questMaster", questMaster);
        meta.set("mysteryBoxes", mysteryBoxes);

        return meta;
    }

    @Override
    protected void init(World world, int mapHeight) {
        MapUtil.initLocation(this.spawn, world, mapHeight);
        MapUtil.initLocation(this.statsNPC, world, mapHeight);
        MapUtil.initLocation(this.deliveryMan, world, mapHeight);
        MapUtil.initLocation(this.questMaster, world, mapHeight);

        mysteryBoxes.forEach(loc -> MapUtil.initLocation(loc.getLeft(), world, mapHeight));
    }
}
