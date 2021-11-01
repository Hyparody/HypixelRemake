package net.hypixel.gamemanager.lobby.map;

import net.hypixel.gamemanager.map.creator.MapDataPoint;
import net.hypixel.gamemanager.map.creator.MapParser;
import net.hypixel.util.collections.pairs.Pair;

public class LobbyMapParser extends MapParser<LobbyMapData> {
    public LobbyMapParser(String name) {
        super(new LobbyMapData(name));
    }

    @Override
    public void handle(MapDataPoint dataPoint) {
        String type = dataPoint.getLines()[0];
        if ("spawn".equals(type)) {
            getMapData().setSpawn(dataPoint.getBukkitLocationOffset());
        } else if ("stats".equals(type)) {
            getMapData().setStatsNPC(dataPoint.getBukkitLocationOffset());
        } else if ("delivery".equals(type)) {
            getMapData().setDeliveryMan(dataPoint.getBukkitLocationOffset());
        } else if ("quests".equals(type)) {
            getMapData().setQuestMaster(dataPoint.getBukkitLocationOffset());
        } else if ("mysterybox".equals(type)) {
            getMapData().mysteryBoxes.add(new Pair<>(dataPoint.getBukkitLocationOffset(), dataPoint.getBlockFace()));
        }
    }
}
