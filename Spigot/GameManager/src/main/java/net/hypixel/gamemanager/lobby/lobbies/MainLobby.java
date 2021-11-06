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
import net.hypixel.util.tasks.Scheduler;
import org.bukkit.entity.Player;

public class MainLobby extends Lobby<LobbyPlayer<MainLobby>, LobbyMapData> {
    int networkCount = 0;

    @Override
    public void enable() {
        setScoreboardText(
                new SBElement("").setTextProvider(pl -> "Rank: " + getPlayerManager().getPlayer(pl).getRankName()),
                new SBElement("").setTextProvider(pl -> "Mystery Dust: &a" + NumberUtils.formatFull(getPlayerManager().getPlayer(pl).getMysteryDust())),
                new SBElement("Achievements: &a4,480"),
                new SBElement("Level: &a164"),
                new SBElement(""),
                new SBElement("").setTextGetter(() -> "Lobby: &a" + (lobbyId + 1)),
                new SBElement("Players: &aLoading...").setTextGetter(() -> "Players: &a" + NumberUtils.formatFull(networkCount)),
                new SBElement(""),
                new SBElement("Baskets Found: &a25&f/&a25")
        );

        Scheduler.scheduleSyncRepeatingTask(() ->
                connectionManager.controller.networkCount().queue().thenAccept(res ->
                        this.networkCount = res.players),
                0, 5);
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
