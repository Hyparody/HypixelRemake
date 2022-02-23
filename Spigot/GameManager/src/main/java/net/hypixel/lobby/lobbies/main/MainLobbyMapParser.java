package net.hypixel.lobby.lobbies.main;

import net.hypixel.lobby.map.LobbyMapParser;
import net.hypixel.gamemanager.map.creator.MapDataPoint;

public class MainLobbyMapParser extends LobbyMapParser<MainLobbyMapData> {
    public MainLobbyMapParser() {
        super(new MainLobbyMapData());
    }

    @Override
    public void handle(MapDataPoint dataPoint) {
        super.handle(dataPoint);
        String type = dataPoint.lines[0];
        if ("trailer".equals(type)) {
            getMapData().trailerNPC = dataPoint.getBukkitLocationOffset();
        }
    }
}
