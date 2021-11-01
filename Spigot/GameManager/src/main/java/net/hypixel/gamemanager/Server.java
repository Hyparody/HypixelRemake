package net.hypixel.gamemanager;

import lombok.Getter;
import lombok.Setter;
import net.hypixel.config.server.ServerConfig;
import net.hypixel.gamemanager.game.Result;
import net.hypixel.gamemanager.map.MapData;
import net.hypixel.gamemanager.map.MapFile;
import net.hypixel.gamemanager.map.MapManager;
import net.hypixel.gamemanager.party.InstancePartyManager;
import net.hypixel.gamemanager.scoreboard.BoardManager;
import net.hypixel.gamemanager.scoreboard.HypixelBoardManager;
import net.hypixel.gamemanager.scoreboard.SBElement;
import net.hypixel.gamemanager.scoreboard.SBoard;
import net.hypixel.network.api.priv.party.Party;
import net.hypixel.network.base.server.ServerInfo;
import net.hypixel.network.base.server.ServerState;
import net.hypixel.network.base.connection.packet.basic.request.RequestIdentifyInstance;
import net.hypixel.network.base.connection.packet.database.response.ResponsePlayerData;
import net.hypixel.network.base.connection.packet.party.response.ResponsePartyByPlayer;
import net.hypixel.network.base.game.GameMode;
import net.hypixel.network.base.game.GameState;
import net.hypixel.util.TextUtils;
import net.hypixel.util.events.EventSubscription;
import net.hypixel.util.events.EventSubscriptions;
import net.hypixel.util.tasks.Scheduler;
import net.ultragrav.serializer.JsonMeta;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventPriority;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerLoginEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Date;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

public abstract class Server<P extends GamePlayer, M extends MapData, MM extends MapManager<M>> extends JavaPlugin implements BaseServer<P> {
    @Getter
    private GamePlayerManager<P> playerManager = null;

    public volatile MasterConnectionManager connectionManager;
    public InstancePartyManager partyManager;

    @Getter
    protected HypixelBoardManager boardManager;

    @Getter
    @Setter
    private MM mapManager;

    @Override
    public void onEnable() {
        //Subscribe to events (for player joins/quits)
        EventSubscriptions.instance.subscribe(this, Server.class);

        connectionManager = new MasterConnectionManager();
        try {
            connectionManager.init(config());
            connectionManager.connect();
        } catch (Exception e) {
            e.printStackTrace();
        }

        playerManager = new GamePlayerManager<>(connectionManager);

        partyManager = new InstancePartyManager();

        GameManager.instance.registerBaseServer(this);

        connectionManager.autoPoll();
    }

    @Override
    public void onDisable() {
        super.onDisable();
    }

    public abstract MM createMapManager(MapFile mapFile);

    @EventSubscription(priority = EventPriority.MONITOR)
    public void onLoginAsync(AsyncPlayerPreLoginEvent e) {
        if (e.getLoginResult() != AsyncPlayerPreLoginEvent.Result.ALLOWED)
            return;
        Result res = canLogin(e.getUniqueId());
        if (!res.isAllowed()) {
            e.disallow(AsyncPlayerPreLoginEvent.Result.KICK_OTHER, res.getMessage());
            return;
        }

        //Load party and player data
        CompletableFuture<ResponsePartyByPlayer> partyFuture = connectionManager.controller.
                partyByPlayer(e.getUniqueId()).queue();

        Party party = partyFuture.join().party;
        partyManager.updatePlayerParty(e.getUniqueId(), party == null ? null : party.getId());

        playerManager.handleLogin(e.getUniqueId());
    }

    @EventSubscription(priority = EventPriority.MONITOR)
    public void onLoginSync(PlayerLoginEvent e) {
        if(e.getResult() != PlayerLoginEvent.Result.ALLOWED) {
            playerManager.handleLoginFail(e.getPlayer().getUniqueId());
            partyManager.updatePlayerParty(e.getPlayer().getUniqueId(), null);
        }
    }

    @EventSubscription
    public void onJoin(PlayerJoinEvent e) {
        Player player = e.getPlayer();
        Result res = canJoin(player);
        if (res.isAllowed()) {
            P pl = getPlayerManager().getPlayer(player.getUniqueId());
            if (pl == null)
                pl = createPlayer(player);
            else
                pl.setPlayer(player);

            playerManager.handleJoin(pl);

            pl.setOnline(true);

            joinServer(pl);

            e.setJoinMessage(null);
        } else {
            playerManager.handleLoginFail(player.getUniqueId()); // Ensure playerdata is removed
            player.kickPlayer(res.getMessage());
        }
    }

    @EventSubscription
    public void onLeave(PlayerQuitEvent e) {
        P pl = getPlayerManager().getPlayer(e.getPlayer());
        pl.setOnline(false);
        partyManager.updatePlayerParty(e.getPlayer().getUniqueId(), null);
        leaveServer(pl);
    }

    protected void setScoreboardText(SBElement... elements) {
        this.boardManager.setScoreboardLines(elements);
    }

    private int updateTicks = 0;

    protected void update() {
        if (boardManager != null && (updateTicks & 1) == 0)
            boardManager.update();
        updateTicks++;
    }

    public abstract ServerConfig config();

    /**
     * Returns whether or not the player is allowed to login
     */
    public abstract Result canLogin(UUID id);

    /**
     * Not sure what the purpose of having both canLogin and canJoin is??
     */
    public abstract Result canJoin(Player player);

    public abstract void joinServer(P player);

    public abstract void leaveServer(P player);

    /**
     * Create a game-specific player object
     */
    public abstract P createPlayer(Player player);

    // UTILITY METHODS
    protected void broadcast(String... messages) {
        for (String message : messages) {
            Bukkit.broadcastMessage(TextUtils.color(message));
        }
    }
}
