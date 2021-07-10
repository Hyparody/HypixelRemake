package net.hypixel.gamemanager.lobby;

import net.hypixel.gamemanager.map.MapData;
import net.hypixel.gamemanager.map.creator.MapDataPoint;
import net.hypixel.gamemanager.map.creator.MapParser;

public class LobbyMapParser extends MapParser<LobbyMapData> {
    public LobbyMapParser() {
        super(new LobbyMapData());
    }

    @Override
    public void handle(MapDataPoint dataPoint) {
        String type = dataPoint.getLines()[0];
        if ("spawn".equals(type)) {
            getMapData().setSpawn(dataPoint.getBukkitLocation());
        } else if ("stats".equals(type)) {
            getMapData().setStatsNPC(dataPoint.getBukkitLocation());
        } else if ("delivery".equals(type)) {
            getMapData().setDeliveryMan(dataPoint.getBukkitLocation());
        } else if ("quests".equals(type)) {
            getMapData().setQuestMaster(dataPoint.getBukkitLocation());
        } else if ("mysterybox".equals(type)) {
            getMapData().mysteryBoxes.add(dataPoint.getBukkitLocation());
        }
    }
}
