package net.hypixel.lobby.lobbies.bedwars;

import net.hypixel.lobby.map.LobbyMap;

public class BedwarsLobbyMap extends LobbyMap<BedwarsLobby, BedwarsLobbyMapData> {
    public BedwarsLobbyMap(BedwarsLobby lobby, BedwarsLobbyMapData mapData) {
        super(lobby, mapData);
    }

    @Override
    public void create() {
        super.create();

//        this.trailerNPC = new TrailerNPC(mapData.trailerNPC);
    }
}
