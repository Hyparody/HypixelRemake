package net.hypixel.gamemanager.lobby.map;

import lombok.Getter;
import lombok.Setter;
import net.hypixel.gamemanager.map.MapData;
import net.hypixel.util.serialization.SerializationUtils;
import net.ultragrav.serializer.GravSerializer;
import net.ultragrav.serializer.Meta;
import org.bukkit.Location;
import org.bukkit.World;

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
    public List<Location> mysteryBoxes = new ArrayList<>(); // TODO: Facing direction

    @Override
    protected void load(Meta meta) {
        GravSerializer serializer = meta.get("spawn");
        spawn = SerializationUtils.deserializeLocation(serializer);

        serializer = meta.get("stats");
        statsNPC = SerializationUtils.deserializeLocation(serializer);

        serializer = meta.get("delivery_man");
        deliveryMan = SerializationUtils.deserializeLocation(serializer);

        serializer = meta.get("quest_master");
        questMaster = SerializationUtils.deserializeLocation(serializer);

        serializer = meta.get("mystery_boxes");
        mysteryBoxes = SerializationUtils.deserializeLocationList(serializer);
    }

    @Override
    protected void save(Meta meta) {
        GravSerializer serializer = new GravSerializer();
        SerializationUtils.serializeLocation(serializer, spawn);
        meta.set("spawn", serializer);

        serializer = new GravSerializer();
        SerializationUtils.serializeLocation(serializer, statsNPC);
        meta.set("stats", serializer);

        serializer = new GravSerializer();
        SerializationUtils.serializeLocation(serializer, deliveryMan);
        meta.set("delivery_man", serializer);

        serializer = new GravSerializer();
        SerializationUtils.serializeLocation(serializer, questMaster);
        meta.set("quest_master", serializer);

        serializer = new GravSerializer();
        SerializationUtils.serializeLocationList(serializer, mysteryBoxes);
        meta.set("mystery_boxes", serializer);
    }

    @Override
    protected void init(World world, int mapHeight) {
        statsNPC.setWorld(world);
        statsNPC.add(0, mapHeight, 0);

        deliveryMan.setWorld(world);
        deliveryMan.add(0, mapHeight, 0);

        questMaster.setWorld(world);
        questMaster.add(0, mapHeight, 0);

        mysteryBoxes.forEach(loc -> loc.setWorld(world));
        mysteryBoxes.forEach(loc -> loc.add(0, mapHeight, 0));
    }
}
