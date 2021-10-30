package net.hypixel.gamemanager.lobby;

import lombok.Getter;
import lombok.Setter;
import net.hypixel.StaticConfig;
import net.hypixel.config.server.LobbyConfig;
import net.hypixel.gamemanager.*;
import net.hypixel.gamemanager.game.Result;
import net.hypixel.gamemanager.lobby.cmd.CmdDebug;
import net.hypixel.gamemanager.lobby.cmd.CmdSpawn;
import net.hypixel.gamemanager.lobby.listeners.BlockEvents;
import net.hypixel.gamemanager.lobby.listeners.ChatEvent;
import net.hypixel.gamemanager.lobby.listeners.DamageEvents;
import net.hypixel.gamemanager.lobby.map.LobbyMapData;
import net.hypixel.gamemanager.map.MapData;
import net.hypixel.gamemanager.map.MapManager;
import net.hypixel.gamemanager.party.InstancePartyManager;
import net.hypixel.gamemanager.scoreboard.BoardManager;
import net.hypixel.gamemanager.scoreboard.HypixelBoardManager;
import net.hypixel.gamemanager.scoreboard.SBElement;
import net.hypixel.gamemanager.scoreboard.SBoard;
import net.hypixel.network.api.priv.party.Party;
import net.hypixel.network.base.connection.packet.basic.request.RequestIdentifyLobby;
import net.hypixel.network.base.connection.packet.database.response.ResponsePlayerData;
import net.hypixel.network.base.connection.packet.party.response.ResponsePartyByPlayer;
import net.hypixel.network.base.map.HypixelMap;
import net.hypixel.network.base.player.PermissionLevel;
import net.hypixel.network.base.server.ServerInfo;
import net.hypixel.network.base.server.ServerState;
import net.hypixel.util.TextUtils;
import net.hypixel.util.events.EventSubscription;
import net.hypixel.util.events.EventSubscriptions;
import net.hypixel.util.tasks.Scheduler;
import net.ultragrav.serializer.GravSerializer;
import net.ultragrav.serializer.JsonMeta;
import net.ultragrav.serializer.compressors.StandardCompressor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventPriority;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerLoginEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The abstract game class
 *
 * @param <T> Type of Player
 * @param <M> Type of MapData
 */
public abstract class Lobby<T extends GamePlayer, M extends LobbyMapData> implements BaseServer<T> {
    private final List<Object> keepReferencesToThese = new ArrayList<>();

    public Logger logger = LoggerFactory.getLogger("Lobby");

    public LobbyConfig config;

    public LobbyConfig config() {
        return config;
    }

    public static final int MAP_HEIGHT = 80;

    //Managers
    @Getter
    private GamePlayerManager<T> playerManager = null;

    @Getter
    @Setter
    private MapManager<M> mapManager;
    @Getter
    private LobbyMap<?, M> map;
    private HypixelBoardManager boardManager;

    public volatile MasterConnectionManager connectionManager;

    public InstancePartyManager partyManager;

    public void onEnable() {
        // Load the config before calling super.onEnable, since it is required
        File configFile = new File("lobby.json");
        if (!configFile.exists())
            throw new IllegalStateException("No lobby.json file found!"); // Unreachable due to GameManager#onEnable
        this.config = LobbyConfig.fromFile(configFile);

        if (this.config.mapSetup) {
            mapSetup();
            return;
        }

        connectionManager = new MasterConnectionManager();
        connectionManager.init(config);
        try {
            connectionManager.connect();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        playerManager = new GamePlayerManager<>(connectionManager);

        partyManager = new InstancePartyManager();

        connectionManager.request(new RequestIdentifyLobby(
                new ServerInfo(config.name, config.ip, config.port),
                config.gameType, ServerState.ONLINE
        ));

        logger.debug("Starting connection polling loop");
        connectionManager.autoPoll();

        logger.info("Enabling Lobby Plugin");

        this.boardManager = new HypixelBoardManager(config, config.gameType == null ? StaticConfig.serverName.toUpperCase() : config.gameType.cleanName.toUpperCase());

        HypixelMap map = connectionManager.controller.getMap(config.map).complete().map;
        byte[] mapBytes = StandardCompressor.instance.decompress(map.map);
        M mapData = MapData.deserialize(new GravSerializer(mapBytes));
        if (mapData == null) throw new IllegalStateException("Invalid MapData received from MasterControl");

        mapManager = new MapManager<>(mapData);
        mapManager.createWorld(80);
        mapManager.getWorld().getBukkitWorld().setSpawnLocation(mapData.getSpawn());

        try {
            this.map = createMap(mapData);
            this.map.create();
        } catch(Exception e) {
            e.printStackTrace();
        }

        GameManager.instance.registerBaseServer(this);

        registerCommands();

        try { //Call the game enable function
            enable();
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error during enable of " + getClass().getName());
        }

        EventSubscriptions.instance.subscribe(this);

        Scheduler.scheduleSyncRepeatingTaskT(this::update, 0, 1);

        setScoreboardText(
                new SBElement("").setTextProvider(pl -> "Rank: " + playerManager.getPlayer(pl).getRankName()),
                new SBElement("Mystery Dust: &a4,522"),
                new SBElement("Achievements: &a4,480"),
                new SBElement("Level: &a164"),
                new SBElement(""),
                new SBElement("Lobby: &a1"),
                new SBElement("Players: &a42,139"), // TODO: Network player count
                new SBElement(""),
                new SBElement("Baskets Found: &a25&f/&a25")
        );

        registerEvents();
    }

    private void registerEvents() {
        keepReferencesToThese.add(new DamageEvents(this));
        keepReferencesToThese.add(new ChatEvent<>(this));
        keepReferencesToThese.add(new BlockEvents(this));
    }

    private int updateTicks = 0;

    public void update() {
        if (boardManager != null && (updateTicks & 1) == 0)
            boardManager.update();
        updateTicks++;
    }

    public String formatChat(T player, String chat) {
        return TextUtils.color(player.getPrefix() + player.getName() + "&f: " + (player.getPermissionLevel() == PermissionLevel.DEFAULT ? "&7" : "&f")) + chat;
    }

    protected Result canLogin(UUID id) {
        return Result.ALLOW;
    }

    protected Result canJoin(Player player) {
        return Result.ALLOW;
    }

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
        if (party != null)
            partyManager.updatePlayerParty(e.getUniqueId(), party.getId());

        playerManager.handleLogin(e.getUniqueId());
    }

    @EventSubscription(priority = EventPriority.MONITOR)
    public void onLoginSync(PlayerLoginEvent e) {
        if (e.getResult() != PlayerLoginEvent.Result.ALLOWED) {
            playerManager.handleLoginFail(e.getPlayer().getUniqueId());
            partyManager.updatePlayerParty(e.getPlayer().getUniqueId(), null);
        }
    }

    @EventSubscription
    public void onJoin(PlayerJoinEvent e) {
        Player player = e.getPlayer();
        Result res = canJoin(player);
        if (res.isAllowed()) {
            T pl = getPlayerManager().getPlayer(player.getUniqueId());
            if (pl == null)
                pl = createPlayer(player);

            playerManager.handleJoin(pl);

            pl.setOnline(true);

            joinServer(pl);

            e.setJoinMessage(null);
        } else {
            playerManager.handleLoginFail(player.getUniqueId());
            player.kickPlayer(res.getMessage());
        }
    }

    @EventSubscription
    public void onLeave(PlayerQuitEvent e) {
        T pl = getPlayerManager().getPlayer(e.getPlayer());
        getPlayerManager().removePlayer(pl); // Immediately unload the player since we don't need their instance anymore
    }

    public void onDisable() {
        disable();
    }

    public void joinServer(T player) {
        player.getPlayer().teleport(mapManager.getLoadedMapData().getSpawn());
        player.sendMessage("&aYou have been teleported to spawn!");
    }

    public abstract void enable();

    public abstract void disable();

    public abstract void mapSetup();

    public abstract T createPlayer(Player player);
    public abstract LobbyMap<?, M> createMap(M mapData);

    protected void setScoreboardText(SBElement... elements) {
        boardManager.setScoreboardLines(elements);
    }

    public void registerCommands() {
        new CmdSpawn(this).register();
        new CmdDebug(this).register();
    }
}
