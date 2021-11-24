package net.hypixel.gamemanager.lobby;

import lombok.Getter;
import lombok.Setter;
import net.hypixel.StaticConfig;
import net.hypixel.config.server.LobbyConfig;
import net.hypixel.gamemanager.BaseServer;
import net.hypixel.gamemanager.GameManager;
import net.hypixel.gamemanager.GamePlayerManager;
import net.hypixel.gamemanager.MasterConnectionManager;
import net.hypixel.gamemanager.game.Result;
import net.hypixel.gamemanager.lobby.cmd.CmdDebug;
import net.hypixel.gamemanager.lobby.cmd.CmdFly;
import net.hypixel.gamemanager.lobby.cmd.CmdProfile;
import net.hypixel.gamemanager.lobby.cmd.CmdSpawn;
import net.hypixel.gamemanager.lobby.items.LobbyItems;
import net.hypixel.gamemanager.lobby.listeners.BlockEvents;
import net.hypixel.gamemanager.lobby.listeners.ChatEvent;
import net.hypixel.gamemanager.lobby.listeners.DamageEvents;
import net.hypixel.gamemanager.lobby.listeners.NoHungerEvent;
import net.hypixel.gamemanager.lobby.map.LobbyMapData;
import net.hypixel.gamemanager.lobby.map.LobbyMapParser;
import net.hypixel.gamemanager.map.MapFile;
import net.hypixel.gamemanager.map.MapManager;
import net.hypixel.gamemanager.party.InstancePartyManager;
import net.hypixel.gamemanager.scoreboard.CustomTeamManager;
import net.hypixel.gamemanager.scoreboard.HypixelBoardManager;
import net.hypixel.gamemanager.scoreboard.SBElement;
import net.hypixel.network.api.priv.party.Party;
import net.hypixel.network.packet.basic.request.RequestServerShutdown;
import net.hypixel.network.packet.party.response.ResponsePartyByPlayer;
import net.hypixel.network.base.map.HypixelMap;
import net.hypixel.network.base.server.BasicServerReport;
import net.hypixel.network.base.server.ServerInfo;
import net.hypixel.network.base.server.ServerState;
import net.hypixel.network.subscriptions.RequestSubscription;
import net.hypixel.network.subscriptions.RequestSubscriptions;
import net.hypixel.player.PermissionLevel;
import net.hypixel.util.TextUtils;
import net.hypixel.util.events.EventSubscription;
import net.hypixel.util.events.EventSubscriptions;
import net.hypixel.util.tasks.Scheduler;
import net.ultragrav.serializer.GravSerializer;
import net.ultragrav.serializer.compressors.StandardCompressor;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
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
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * The abstract game class
 *
 * @param <T> Type of Player
 * @param <M> Type of MapData
 */
public abstract class Lobby<T extends LobbyPlayer<? extends Lobby<T, M>>, M extends LobbyMapData> implements BaseServer<T> {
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
    private HypixelBoardManager<T> boardManager;

    public volatile MasterConnectionManager connectionManager;

    public InstancePartyManager partyManager;

    public int lobbyId = -1;
    public LobbyState state = LobbyState.STARTING;

    public List<BasicServerReport> currentLobbiesOfType = new ArrayList<>();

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

        connectionManager.controller.identifyLobby(
                new ServerInfo(config.name, config.ip, config.port),
                config.gameType, ServerState.ONLINE, config.map
        ).queue().thenAccept(res -> lobbyId = res.id);

        logger.debug("Starting connection polling loop");
        connectionManager.autoPoll();

        logger.info("Enabling Lobby Plugin");

        this.boardManager = new HypixelBoardManager<>(this, config.gameType == null ? StaticConfig.serverName.toUpperCase() : config.gameType.cleanName.toUpperCase());

        HypixelMap map = connectionManager.controller.getMap(config.map).complete().map;
        byte[] mapBytes = StandardCompressor.instance.decompress(map.map);
        MapFile mapFile = new MapFile(new GravSerializer(mapBytes));

        mapManager = new MapManager<>(getParser(), mapFile);
        mapManager.createWorld(80);
        mapManager.getWorld().getBukkitWorld().setSpawnLocation(mapManager.data.getSpawn());

        try {
            this.map = createMap(mapManager.data);
            this.map.create();
        } catch (Exception e) {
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
        RequestSubscriptions.getInstance().subscribe(this);

        Scheduler.scheduleSyncRepeatingTaskT(this::update, 0, 1);

        registerEvents();

        state = LobbyState.ONLINE;

        masterUpdate();
    }

    private void registerEvents() {
        keepReferencesToThese.add(new DamageEvents(this));
        keepReferencesToThese.add(new ChatEvent<>(this));
        keepReferencesToThese.add(new BlockEvents(this));
        keepReferencesToThese.add(new NoHungerEvent(this));
    }

    private int updateTicks = 0;
    private int requestTicks = 0;

    public void update() {
        if (boardManager != null && (updateTicks & 1) == 0)
            boardManager.update();
        updateTicks++;

        if (requestTicks++ >= 100) {
            requestTicks = 0;
            masterUpdate();
        }
    }

    public void masterUpdate() {
        connectionManager.controller.listLobbiesByType(this.config.gameType)
                .queue().thenAccept(res -> this.currentLobbiesOfType = res.getReportList());
    }

    public String formatChat(T player, String chat) {
        return TextUtils.color(player.getPrefix() + player.getName() + "&f: " + (player.getPermissionLevel() == PermissionLevel.DEFAULT ? "&7" : "&f")) + chat;
    }

    protected Result canLogin(UUID id) {
        if (state == LobbyState.STARTING) return new Result(false, "Lobby still starting.");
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
            else
                pl.setPlayer(player);

            try {
                playerManager.handleJoin(pl);
            } catch (Exception ex) {
                logger.error("Encountered an error handling join for " + e.getPlayer().getName() +
                        ". They have been kicked and told to retry later.", ex);
                e.getPlayer().kickPlayer("An error occurred while logging in. Please try again later.");
                return;
            }

            pl.setOnline(true);

            boardManager.onJoin(pl);
            joinServer(pl);

            String joinMessage = null;
            PermissionLevel level = pl.getPermissionLevel();
            if (level == PermissionLevel.MVP_P) {
                joinMessage = TextUtils.color(pl.getPrefix() + pl.getDisplayName() + "&6 spooked into the lobby!");
            } else if (level == PermissionLevel.MVP_PP) {
                joinMessage = TextUtils.color("&b>&c>&a> " + pl.getPrefix() + pl.getDisplayName() + "&6 spooked into the lobby! &a<&c<&b<");
            }

            e.setJoinMessage(joinMessage);
        } else {
            playerManager.handleLoginFail(player.getUniqueId());
            player.kickPlayer(res.getMessage());
        }
    }

    public void updatePrefix(LobbyPlayer<? extends Lobby<?, ?>> player) {
        CustomTeamManager.set(player.getPlayer().getName(), TextUtils.color(player.getPrefix()), "");
        player.getPlayer().setPlayerListName(TextUtils.color(player.getPrefix()) + player.getPlayer().getName());
    }

    @EventSubscription
    public void onLeave(PlayerQuitEvent e) {
        T pl = getPlayerManager().getPlayer(e.getPlayer());
        getPlayerManager().removePlayer(pl); // Immediately unload the player since we don't need their instance anymore

        e.setQuitMessage(null);
    }

    public void onDisable() {
        disable();
    }

    public void joinServer(T player) {

        //Notify master control of the join
        connectionManager.controller.updatePlayerServer(player.getId()).queue();

        player.getPlayer().setGameMode(GameMode.ADVENTURE);
        player.getPlayer().teleport(mapManager.getData().getSpawn());

        if (player.getPermissionLevel().inherits(PermissionLevel.VIP)) {
            player.getPlayer().setAllowFlight(true);
            player.getPlayer().setFlying(true);
        }

        /* Add lobby items to hotbar */
        player.getPlayer().getInventory().setItem(0, LobbyItems.LOBBY_COMPASS.getItem(player));
        player.getPlayer().getInventory().setItem(1, LobbyItems.PROFILE.getItem(player));
        player.getPlayer().getInventory().setItem(4, LobbyItems.COLLECTIBLES.getItem(player));
        player.getPlayer().getInventory().setItem(7, LobbyItems.VISIBILITY.getItem(player));
        player.getPlayer().getInventory().setItem(8, LobbyItems.LOBBY_SELECTOR.getItem(player));

        /* Set Prefix/Suffix */
        updatePrefix(player);
    }

    public abstract void enable();

    public abstract void disable();

    public abstract void mapSetup();

    public abstract T createPlayer(Player player);

    public abstract LobbyMap<?, M> createMap(M mapData);

    @SafeVarargs
    protected final void setScoreboardText(SBElement<T>... elements) {
        boardManager.setScoreboardLines(elements);
    }

    public void registerCommands() {
        new CmdSpawn(this).register();
        new CmdDebug(this).register();
        new CmdFly(this).register();

        new CmdProfile(this).register();
    }

    protected abstract LobbyMapParser<M> getParser();

    @RequestSubscription
    public void onShutdown(RequestServerShutdown req) {
        if (req.force) {
            Bukkit.shutdown();
        } else {
            Bukkit.broadcastMessage("Restarting in 10 seconds");
            Scheduler.scheduleSyncDelayedTask(Bukkit::shutdown, 10);
        }
    }
}
