package net.hypixel.gamemanager.lobby.lobbies;

import net.hypixel.gamemanager.lobby.Lobby;
import net.hypixel.gamemanager.lobby.map.LobbyMapData;
import net.hypixel.gamemanager.lobby.LobbyPlayer;

public class MainLobby extends Lobby<LobbyPlayer<MainLobby>, LobbyMapData> {
    private boolean mapMode = false;

    @Override
    public void enable() {
    }

    @Override
    public void disable() {
    }

    @Override
    public void mapSetup() {
        this.mapMode = true;
    }
}
