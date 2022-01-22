package net.hypixel.gamemanager.lobby.lobbies.main;

import net.hypixel.gamemanager.lobby.lobbies.main.MainLobbyMapData;
import net.hypixel.gamemanager.lobby.map.LobbyMapParser;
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
