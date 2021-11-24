package net.hypixel.gamemanager.scoreboard;

import lombok.Getter;
import lombok.Setter;
import net.hypixel.gamemanager.BaseServer;
import net.hypixel.gamemanager.GamePlayer;
import net.hypixel.player.HypixelPlayer;
import net.hypixel.util.events.EventSubscription;
import net.hypixel.util.events.EventSubscriptions;
import org.bukkit.Bukkit;
import org.bukkit.event.EventPriority;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.*;

public class BoardManager<T extends GamePlayer> {
    public static BoardManager<?> instance;

    private BaseServer<T> server;

    private List<SBoard<T>> loaded = new ArrayList<>();
    private final Map<UUID, SBPlayer<T>> players = new HashMap<>();

    @Setter
    @Getter
    private SBoard<T> defaultBoard;

    public BoardManager(SBoard<T> defaultBoard) {
        instance = this;

        this.defaultBoard = defaultBoard;
        EventSubscriptions.instance.subscribe(this);
        invalidatePlayers();
    }

    public void update() {
        for (SBPlayer<T> player : players.values()) {
            if (player.getCurrentBoard() != null)
                player.getCurrentBoard().update(player);
        }
    }

    public List<SBPlayer<T>> getPlayers() {
        return new ArrayList<>(players.values());
    }

    public SBPlayer<T> getPlayer(UUID uuid) {
        return players.get(uuid);
    }

    /**
     * Re-creates everyone's SBPlayer object and sets everyone's board to the default board
     */
    public void invalidatePlayers() {
        this.players.clear();
        Bukkit.getOnlinePlayers().forEach(p -> {
            SBPlayer<T> player = new SBPlayer<>(server.getPlayerManager().getPlayer(p));
            players.put(p.getUniqueId(), player);
            if (defaultBoard != null)
                player.addBoard(defaultBoard);
            SBoard.validateScoreboard(player);
        });
    }

    public List<SBoard<T>> getLoaded() {
        return this.loaded;
    }

    @EventSubscription(priority = EventPriority.LOW)
    private void onJoin(PlayerJoinEvent event) {
        SBPlayer<T> player = new SBPlayer<>(server.getPlayerManager().getPlayer(event.getPlayer()));
        players.remove(player.getPlayer().getId());
        players.put(player.getPlayer().getId(), player);
        if (defaultBoard != null)
            player.addBoard(defaultBoard);
    }

    @EventSubscription(priority = EventPriority.MONITOR)
    private void onQuit(PlayerQuitEvent event) {
        players.remove(event.getPlayer().getUniqueId());
    }
}
