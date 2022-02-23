package net.hypixel.lobby.lobbies.bedwars;

import net.hypixel.lobby.map.LobbyMapParser;
import net.hypixel.gamemanager.map.creator.MapDataPoint;

public class BedwarsLobbyMapParser extends LobbyMapParser<BedwarsLobbyMapData> {
    public BedwarsLobbyMapParser() {
        super(new BedwarsLobbyMapData());
    }

    @Override
    public void handle(MapDataPoint dataPoint) {
        super.handle(dataPoint);
//        String type = dataPoint.lines[0];
//        if ("trailer".equals(type)) {
//            getMapData().trailerNPC = dataPoint.getBukkitLocationOffset();
//        }
    }
}
