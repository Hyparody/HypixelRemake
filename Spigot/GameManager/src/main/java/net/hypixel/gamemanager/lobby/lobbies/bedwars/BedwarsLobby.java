package net.hypixel.gamemanager.lobby.lobbies.bedwars;

import net.hypixel.gamemanager.cmd.map.CmdMapdata;
import net.hypixel.gamemanager.lobby.Lobby;
import net.hypixel.gamemanager.lobby.LobbyPlayer;
import net.hypixel.gamemanager.lobby.lobbies.main.MainLobbyMap;
import net.hypixel.gamemanager.lobby.lobbies.main.MainLobbyMapData;
import net.hypixel.gamemanager.lobby.map.LobbyMap;
import net.hypixel.gamemanager.lobby.map.LobbyMapParser;
import net.hypixel.gamemanager.lobby.lobbies.main.MainLobbyMapParser;
import net.hypixel.gamemanager.scoreboard.SBElement;
import net.hypixel.player.levelling.BedwarsLevel;
import net.hypixel.util.TextUtils;
import net.hypixel.util.math.NumberUtils;
import org.bukkit.entity.Player;

/**
 * TODO: You get 500 bedwars exp on first join
 */
public class BedwarsLobby extends Lobby<BedwarsLobbyPlayer, BedwarsLobbyMapData> {
    int networkCount = 0;

    @Override
    public void enable() {
        setScoreboardText(
                new SBElement<BedwarsLobbyPlayer>("").setTextProvider(pl -> "Level: " + pl.getBedwarsPrestige().color + pl.getBedwarsLevel() + "✫"),
                new SBElement<>(""),
                new SBElement<BedwarsLobbyPlayer>("").setTextProvider(pl -> "Progress: &b"
                        + NumberUtils.toReadableNumber(pl.getBedwarsExp() - BedwarsLevel.getTotalExpForLevel(pl.getBedwarsLevel()), 1) + "&7/&a"
                        + NumberUtils.toReadableNumber(BedwarsLevel.getExpForLevel(pl.getBedwarsLevel()), 1)),
                new SBElement<BedwarsLobbyPlayer>("").setTextProvider(pl -> " &8[" + TextUtils.progressBar(10,
                        pl.getBedwarsExp() - BedwarsLevel.getTotalExpForLevel(pl.getBedwarsLevel()),
                        BedwarsLevel.getExpForLevel(pl.getBedwarsLevel()), 'b', '7', '■') + "&8]"),
                new SBElement<>(""),
                new SBElement<BedwarsLobbyPlayer>("").setTextProvider(pl -> "Loot Chests: &e" + NumberUtils.formatFull(pl.getTotalBoxes())),
                new SBElement<>(""),
                new SBElement<BedwarsLobbyPlayer>("").setTextProvider(pl -> "Coins: &6" + NumberUtils.formatFull(pl.getCoins())),
                new SBElement<>(""),
                new SBElement<BedwarsLobbyPlayer>("").setTextProvider(pl -> "Total Kills: &a" + NumberUtils.formatFull(pl.getTotalKills())),
                new SBElement<BedwarsLobbyPlayer>("").setTextProvider(pl -> "Total Wins: &a" + NumberUtils.formatFull(pl.getWins()))
        );
    }

    @Override
    public void masterUpdate() {
        super.masterUpdate();

        connectionManager.controller.networkCount().thenAccept(res ->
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
    protected LobbyMapParser<BedwarsLobbyMapData> getParser() {
        return new BedwarsLobbyMapParser();
    }

    @Override
    public BedwarsLobbyPlayer createPlayer(Player player) {
        return new BedwarsLobbyPlayer(player, this);
    }

    @Override
    public LobbyMap<?, BedwarsLobbyMapData> createMap(BedwarsLobbyMapData mapData) {
        return new BedwarsLobbyMap(this, mapData);
    }
}
