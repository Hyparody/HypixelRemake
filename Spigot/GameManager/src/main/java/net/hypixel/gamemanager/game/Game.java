package net.hypixel.gamemanager.game;

import lombok.Getter;
import lombok.Setter;
import net.hypixel.config.server.InstanceConfig;
import net.hypixel.gamemanager.GamePlayer;
import net.hypixel.gamemanager.Server;
import net.hypixel.gamemanager.map.MapData;
import net.hypixel.gamemanager.map.MapFile;
import net.hypixel.gamemanager.map.MapManager;
import net.hypixel.gamemanager.queue.QueueState;
import net.hypixel.gamemanager.scoreboard.HypixelBoardManager;
import net.hypixel.network.base.connection.packet.basic.request.RequestIdentifyInstance;
import net.hypixel.network.base.connection.packet.basic.request.RequestServerShutdown;
import net.hypixel.network.base.connection.packet.map.response.ResponseMap;
import net.hypixel.network.base.game.GameState;
import net.hypixel.network.base.server.ServerInfo;
import net.hypixel.network.base.server.ServerState;
import net.hypixel.network.subscriptions.RequestSubscription;
import net.hypixel.network.subscriptions.RequestSubscriptions;
import net.hypixel.util.events.EventSubscriptions;
import net.hypixel.util.tasks.Scheduler;
import net.hypixel.util.timings.TimingManager;
import net.ultragrav.serializer.GravSerializer;
import net.ultragrav.serializer.compressors.StandardCompressor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.io.File;
import java.util.Collections;

/**
 * The abstract game class
 *
 * @param <T> Type of Player
 * @param <M> Type of MapData
 */
public abstract class Game<T extends GamePlayer, M extends MapData, MM extends MapManager<M>> extends Server<T, M, MM> {
    public InstanceConfig config;

    public InstanceConfig config() {
        return config;
    }

    public static final int MAP_HEIGHT = 80;

    @Getter
    @Setter
    private GameState gameState = GameState.QUEUE;

    private byte[] mapBytes = null;

    @Getter
    private QueueState queueState;

    private boolean restarting = false;

    public void onEnable() {
        File configFile = new File("instance.json");
        if (!configFile.exists()) throw new IllegalStateException("No instance.json found!");
        // Load the config before calling super.onEnable, since it is required
        this.config = InstanceConfig.fromFile(configFile);

        if (this.config.mapSetup) {
            mapSetup();
            return;
        }

        super.onEnable();
        System.out.println("Enabling Game Plugin");

        boardManager = new HypixelBoardManager(config, config.gameType.cleanName.toUpperCase());

        identifyInstance(); // TODO: Move somewhere else?

        EventSubscriptions.instance.subscribe(this, Game.class);
        RequestSubscriptions.getInstance().subscribe(this);

        Scheduler.scheduleSyncRepeatingTaskT(this::update, 0, 1);

        try { //Call the game enable function
            setup();
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error during enable of " + getClass().getName());
        }
        reset();
    }

    @Override
    public void onDisable() {
        super.onDisable();

        matchMakerExit(); // Leave the matchmaker
        disable();

        getPlayerManager().flushSaveQueue();
        getPlayerManager().clear();

        for (Player player : Bukkit.getOnlinePlayers()) {
            Result res = canJoin(player);
            if (res.isAllowed()) {
                getPlayerManager().addPlayer(createPlayer(player));
            } else {
                player.kickPlayer(res.getMessage());
            }
        }
    }

    public void reset() {
        System.out.println("Resetting...");
        matchMakerExit();
        disable();

        // Reset the player manager
        getPlayerManager().clear();
        //For every player, if they're not allowed online, kick them, otherwise, add them to the player manager
        for (Player player : Bukkit.getOnlinePlayers()) {
            Result res = canJoin(player);
            if (res.isAllowed()) {
                getPlayerManager().addPlayer(createPlayer(player));
            } else {
                player.kickPlayer(res.getMessage());
            }
        }

        if (restarting) {
            Bukkit.shutdown();
            return;
        }

        resetMap();

        enable();

        setGameState(GameState.QUEUE);

        System.out.println("Reentering MatchMaker...");
        matchMakerEnter(); //Start match making

        startLobby();
    }

    /**
     * Clean up
     */
    public void resetMap() {
        if (getMapManager() != null && getMapManager().getWorld() != null) {
            getMapManager().deleteWorld();
        }

        //Check if map bytes have already been received.
        if (this.mapBytes == null) { //Request map bytes from master control.
            ResponseMap map = connectionManager.controller.getMap(config.map).complete();
            this.mapBytes = StandardCompressor.instance.decompress(map.map.map); //lol
        }

        TimingManager.startTiming("map.data.deserialize");
        MapFile mapFile = new MapFile(new GravSerializer(this.mapBytes));
        TimingManager.endTiming("map.data.deserialize");

        setMapManager(createMapManager(mapFile));
    }

    /**
     * Get the file that contains the lobby schematic
     */
    public File getDefaultLobbySchematicFile() {
        return new File(getDataFolder(), "lobby.schem");
    }

    /**
     * Get the file that contains the map data
     */
    public File getMapDataFile() {
        return new File(getDataFolder(), "map.map");
    }

    @Override
    public void joinServer(T player) {
        if (getGameState() == GameState.QUEUE) {

            //Notify master control of the join.
            connectionManager.controller.updatePlayerCount(getPlayerManager().getPlayers().size(), Collections.singletonList(player.getId()));

            broadcast("§7" + player.getName() + "§e has joined (§b" + Bukkit.getOnlinePlayers().size() + "§e/§b" + getMaxPlayers() + "§e)!");
            joinQueue(player);
        } else {
            joinGame(player);
        }
    }

    /**
     * Add this instance to the match maker
     */
    private void matchMakerEnter() {
        connectionManager.controller.enterMatchMaker(getMaxPlayers(), getPlayerManager().getPlayers().size()).queue();
    }

    /**
     * Remove this instance from the match maker
     */
    private void matchMakerExit() {
        connectionManager.controller.exitMatchMaker().queue();
    }

    public void update() {
        if (queueState.getStatus() == QueueState.Status.COUNTING_DOWN) {
            queueState.update();
        }

        super.update();
    }

    @Override
    public void leaveServer(T player) {
        leaveGame(player);
    }

    /**
     * Create a game-specific player object
     */
    public abstract T createPlayer(Player player);

    /**
     * Called when a player joins the game.
     */
    public abstract void joinGame(T player);

    /**
     * Called when a player joins the queue.
     */
    public abstract void joinQueue(T player);

    /**
     * Called when a player leaves the game.
     */
    public abstract void leaveGame(T player);

    /**
     * Start the game
     */
    public abstract void startGame();

    public void startLobby() {
        queueState = new QueueState(20 * 20, (getMaxPlayers() * 7)/8, () -> {
            matchMakerExit();
            startGame();
        });
    }

    /**
     * End the game
     */
    public abstract void endGame();

    /**
     * Enable the game
     */
    public void enable() {
    }

    /**
     * Disable the game
     */
    public void disable() {
    }

    /**
     * Setup registries and essentials for the game
     */
    public abstract void setup();

    /**
     * Setup as map mode
     */
    public abstract void mapSetup();

    /**
     * Get the max amount of players allowed to play this game
     */
    public abstract int getMaxPlayers();

    public void identifyInstance() {
        connectionManager.client.request(
                new RequestIdentifyInstance(
                        new ServerInfo(
                                config.name,
                                config.ip,
                                config.port
                        ),
                        config.gameMode,
                        config.map,
                        gameState,
                        ServerState.ONLINE
                )
        );
    }

    @RequestSubscription
    public void onShutdownRequest(RequestServerShutdown req) {
        if (req.force) {
            Bukkit.shutdown();
        } else {
            this.restarting = true;
        }
    }
}
