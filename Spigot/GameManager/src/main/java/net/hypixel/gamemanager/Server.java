package net.hypixel.gamemanager;

import lombok.Getter;
import lombok.Setter;
import net.hypixel.gamemanager.game.Result;
import net.hypixel.gamemanager.map.MapData;
import net.hypixel.gamemanager.map.MapManager;
import net.hypixel.gamemanager.party.InstancePartyManager;
import net.hypixel.gamemanager.scoreboard.BoardManager;
import net.hypixel.gamemanager.scoreboard.SBElement;
import net.hypixel.gamemanager.scoreboard.SBoard;
import net.hypixel.network.api.priv.party.Party;
import net.hypixel.network.base.ServerInfo;
import net.hypixel.network.base.ServerState;
import net.hypixel.network.base.connection.packet.basic.request.RequestIdentifyInstance;
import net.hypixel.network.base.connection.packet.basic.RequestIdentifyInstance;
import net.hypixel.network.base.connection.packet.database.response.ResponsePlayerData;
import net.hypixel.network.base.connection.packet.party.response.ResponsePartyById;
import net.hypixel.network.base.connection.packet.party.response.ResponsePartyByPlayer;
import net.hypixel.network.base.control.MasterController;
import net.hypixel.network.base.game.GameMode;
import net.hypixel.network.base.game.GameState;
import net.hypixel.network.base.game.GameType;
import net.hypixel.util.TextUtils;
import net.hypixel.util.events.EventSubscription;
import net.hypixel.util.events.EventSubscriptions;
import net.ultragrav.serializer.JsonMeta;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventPriority;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerLoginEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.junit.runner.Request;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

@Getter
public abstract class Server<P extends GamePlayer, M extends MapData, MM extends MapManager<M>> extends JavaPlugin {
    private GamePlayerManager<P> playerManager = null;

    public volatile MasterConnectionManager connectionManager;
    public MasterController masterController;
    public InstancePartyManager partyManager;

    private final Map<UUID, JsonMeta> loadedData = new ConcurrentHashMap<>();

    private BoardManager boardManager;

    @Setter
    private MM mapManager;

    @Override
    public void onEnable() {
        //Subscribe to events (for player joins/quits)
        EventSubscriptions.instance.subscribe(this, Server.class);

        playerManager = new GamePlayerManager<>(connectionManager.client);

        partyManager = new InstancePartyManager();

        boardManager = new BoardManager(new SBoard("main", new SBElement("&e&lTODO: Game name")));
    }

    public abstract MM createMapManager(M mapData);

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
        CompletableFuture<ResponsePartyByPlayer> partyFuture = masterController.
                partyByPlayer(e.getUniqueId()).queue();

        CompletableFuture<ResponsePlayerData> playerDataFuture = masterController.
                playerData(e.getUniqueId()).queue();

        Party party = partyFuture.join().party;
        partyManager.updatePlayerParty(e.getUniqueId(), party.getId());

        JsonMeta data = playerDataFuture.join().data;
        loadedData.put(e.getUniqueId(), data);
    }

    @EventSubscription(priority = EventPriority.MONITOR)
    public void onLoginSync(PlayerLoginEvent e) {
        if(e.getResult() != PlayerLoginEvent.Result.ALLOWED) {
            loadedData.remove(e.getPlayer().getUniqueId());
            partyManager.updatePlayerParty(e.getPlayer().getUniqueId(), null);
        }
    }

    @EventSubscription
    public void onJoin(PlayerJoinEvent e) {
        Player player = e.getPlayer();
        Result res = canJoin(player);
        JsonMeta data = loadedData.remove(e.getPlayer().getUniqueId());
        if (res.isAllowed()) {
            P pl = getPlayerManager().getPlayer(player.getUniqueId());
            if (pl == null)
                pl = createPlayer(player);

            if(data == null) throw new IllegalStateException("PROBLEM: No player data was loaded for " + e.getPlayer().getName() + ".");
            pl.updateData(data);

            pl.setOnline(true);
            getPlayerManager().addPlayer(pl);

            joinServer(pl);

            e.setJoinMessage(null);
        } else {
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
        SBoard board = this.boardManager.getDefaultBoard();
        board.clear();
        for (SBElement element : elements) {
            board.addElement(element);
        }
        board.addElement(new SBElement("&ewww.hyparody.net"));
    }

    private int updateTicks = 0;

    protected void update() {
        if (boardManager != null && updateTicks % 4 == 0)
            boardManager.update();
        updateTicks++;
    }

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

    //Master control
    public void connectMaster(String remote, int port, String apiKey) {
        connectionManager = new MasterConnectionManager();
        try {
            connectionManager.init(remote, port, apiKey);
            connectionManager.connect();
        } catch (Exception e) {
            e.printStackTrace();
        }
        masterController = new MasterController(connectionManager.client);
    }

    public void identifyInstance(String name, GameMode gameMode, GameState state) {
        connectionManager.client.request(
                new RequestIdentifyInstance(
                        new ServerInfo(name,
                                Bukkit.getIp(),
                                Bukkit.getPort()),
                        gameMode,
                        state,
                        ServerState.ONLINE));
    }

    // UTILITY METHODS
    protected void broadcast(String... messages) {
        for (String message : messages) {
            Bukkit.broadcastMessage(TextUtils.color(message));
        }
    }
}
