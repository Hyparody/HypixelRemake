package net.hypixel.gamemanager.lobby.map;

import net.hypixel.gamemanager.map.creator.MapDataPoint;
import net.hypixel.gamemanager.map.creator.MapParser;
import net.hypixel.util.collections.pairs.Pair;

public abstract class LobbyMapParser<T extends LobbyMapData> extends MapParser<T> {
    public LobbyMapParser(T mapData) {
        super(mapData);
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
