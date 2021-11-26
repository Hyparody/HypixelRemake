package net.hypixel.gamemanager.lobby.lobbies.main;

import net.hypixel.gamemanager.lobby.map.LobbyMap;

public class MainLobbyMap extends LobbyMap<MainLobby, MainLobbyMapData> {
    public TrailerNPC trailerNPC;

    public MainLobbyMap(MainLobby lobby, MainLobbyMapData mapData) {
        super(lobby, mapData);
    }

    @Override
    public void create() {
        super.create();

//        this.trailerNPC = new TrailerNPC(mapData.trailerNPC);
    }
}
