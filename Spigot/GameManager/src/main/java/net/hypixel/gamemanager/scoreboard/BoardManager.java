package net.hypixel.gamemanager.scoreboard;

import lombok.Getter;
import lombok.Setter;
import net.hypixel.util.events.EventSubscription;
import net.hypixel.util.events.EventSubscriptions;
import org.bukkit.Bukkit;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.ArrayList;
import java.util.List;

public class BoardManager {
    public static BoardManager instance;

    private List<SBoard> loaded = new ArrayList<>();
    private List<SBPlayer> players = new ArrayList<>();

    @Setter
    @Getter
    private SBoard defaultBoard;

    public BoardManager(SBoard defaultBoard) {
        instance = this;

        this.defaultBoard = defaultBoard;
        EventSubscriptions.instance.subscribe(this);
        invalidatePlayers();
    }

    public void update() {
        for (SBPlayer player : players) {
            if (player.getCurrentBoard() != null)
                player.getCurrentBoard().update(player);
        }
    }

    public List<SBPlayer> getPlayers() {
        return players;
    }

    /**
     * Re-creates everyone's SBPlayer object and sets everyone's board to the default board
     */
    public void invalidatePlayers() {
        this.players.clear();
        Bukkit.getOnlinePlayers().forEach(p -> {
            SBPlayer player = new SBPlayer(p);
            players.add(player);
            if (defaultBoard != null)
                player.addBoard(defaultBoard);
            SBoard.validateScoreboard(player);
        });
    }

    public List<SBoard> getLoaded() {
        return this.loaded;
    }

    @EventSubscription
    private void onJoin(PlayerJoinEvent event) {
        SBPlayer player = new SBPlayer(event.getPlayer());
        players.remove(player);
        players.add(player);
        if (defaultBoard != null)
            player.addBoard(defaultBoard);
    }

    @EventSubscription
    private void onQuit(PlayerQuitEvent event) {
        players.remove(new SBPlayer(event.getPlayer()));
    }
}
