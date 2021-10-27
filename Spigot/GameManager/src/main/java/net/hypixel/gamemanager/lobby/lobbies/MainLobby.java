package net.hypixel.gamemanager.lobby.lobbies;

import net.hypixel.gamemanager.cmd.map.CmdMapdata;
import net.hypixel.gamemanager.lobby.Lobby;
import net.hypixel.gamemanager.lobby.LobbyMap;
import net.hypixel.gamemanager.lobby.map.LobbyMapData;
import net.hypixel.gamemanager.lobby.LobbyPlayer;
import net.hypixel.gamemanager.lobby.map.LobbyMapParser;
import org.bukkit.entity.Player;

public class MainLobby extends Lobby<LobbyPlayer<MainLobby>, LobbyMapData> {
    @Override
    public void enable() {
    }

    @Override
    public void disable() {
    }

    @Override
    public void mapSetup() {
        new CmdMapdata<>(LobbyMapParser::new).register();
    }

    @Override
    public LobbyPlayer<MainLobby> createPlayer(Player player) {
        return new LobbyPlayer<>(player, this);
    }

    @Override
    public LobbyMap<?, LobbyMapData> createMap(LobbyMapData mapData) {
        return new LobbyMap<>(this, mapData);
    }
}
