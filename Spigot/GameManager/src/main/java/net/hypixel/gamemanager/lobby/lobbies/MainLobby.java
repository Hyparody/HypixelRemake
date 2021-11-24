package net.hypixel.gamemanager.lobby.lobbies;

import net.hypixel.gamemanager.cmd.map.CmdMapdata;
import net.hypixel.gamemanager.lobby.Lobby;
import net.hypixel.gamemanager.lobby.LobbyMap;
import net.hypixel.gamemanager.lobby.LobbyPlayer;
import net.hypixel.gamemanager.lobby.map.LobbyMapData;
import net.hypixel.gamemanager.lobby.map.LobbyMapParser;
import net.hypixel.gamemanager.lobby.map.MainLobbyMapParser;
import net.hypixel.gamemanager.scoreboard.SBElement;
import net.hypixel.util.math.NumberUtils;
import org.bukkit.entity.Player;

public class MainLobby extends Lobby<LobbyPlayer<MainLobby>, LobbyMapData> {
    int networkCount = 0;

    @Override
    public void enable() {
        setScoreboardText(
                new SBElement<LobbyPlayer<MainLobby>>("").setTextProvider(pl -> "Rank: " + pl.getRankName()),
                new SBElement<LobbyPlayer<MainLobby>>("").setTextProvider(pl -> "Mystery Dust: &a" + NumberUtils.formatFull(pl.getMysteryDust())),
                new SBElement<>("Achievements: &a4,480"),
                new SBElement<LobbyPlayer<MainLobby>>("").setTextProvider(pl -> "Level: &a" + NumberUtils.formatFull(pl.getNetworkLevel())),
                new SBElement<>(""),
                new SBElement<LobbyPlayer<MainLobby>>("").setTextGetter(() -> "Lobby: &a" + (lobbyId + 1)),
                new SBElement<LobbyPlayer<MainLobby>>("Players: &aLoading...").setTextGetter(() -> "Players: &a" + NumberUtils.formatFull(networkCount)),
                new SBElement<>(""),
                new SBElement<>("Baskets Found: &a25&f/&a25")
        );
    }

    @Override
    public void masterUpdate() {
        super.masterUpdate();

        connectionManager.controller.networkCount().queue().thenAccept(res ->
                this.networkCount = res.players);
    }

    @Override
    public void disable() {
    }

    @Override
    public void mapSetup() {
        new CmdMapdata().register();
    }

    @Override
    protected LobbyMapParser<LobbyMapData> getParser() {
        return new MainLobbyMapParser();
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
