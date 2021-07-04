package net.hypixel.gamemanager.lobby;

import lombok.Getter;
import lombok.Setter;
import net.hypixel.gamemanager.HypixelPlayer;
import net.hypixel.gamemanager.PlayerManager;
import net.hypixel.gamemanager.game.Result;
import net.hypixel.gamemanager.map.MapData;
import net.hypixel.gamemanager.map.MapManager;
import net.hypixel.network.base.game.GameState;
import net.hypixel.util.events.EventSubscription;
import net.hypixel.util.events.EventSubscriptions;
import net.hypixel.util.timings.TimingManager;
import net.ultragrav.asyncworld.schematics.Schematic;
import net.ultragrav.serializer.GravSerializer;
import net.ultragrav.serializer.compressors.StandardCompressor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.UUID;

/**
 * The abstract game class
 *
 * @param <T> Type of Player
 * @param <M> Type of MapData
 */
@Getter
public abstract class Lobby<T extends HypixelPlayer, M extends MapData> extends JavaPlugin {
    public static final int MAP_HEIGHT = 80;

    private PlayerManager<T> playerManager = null;

    @Setter
    private GameState gameState = GameState.QUEUE;

    @Setter
    private MapManager<M> mapManager;

    public void onEnable() {
        System.out.println("Enabling Lobby Plugin");

        //Subscribe to events (for player joins/quits)
        EventSubscriptions.instance.subscribe(this, Lobby.class);

        playerManager = new PlayerManager<>();

        try { //Call the game enable function
            enable();
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error during enable of " + getClass().getName());
        }
        reset();
    }

    public void reset() {
        cleanup();
        // Create the player manager
        playerManager.clear();
        try {
            TimingManager.startTiming("map.data.deserialize");
            M mapData = MapData.deserialize(new GravSerializer(new FileInputStream(getMapDataFile()), StandardCompressor.instance));
            TimingManager.endTiming("map.data.deserialize");

            mapManager = new MapManager<>(mapData, new Schematic(new FileInputStream(getDefaultLobbySchematicFile()), null));
        } catch (IOException e) {
            e.printStackTrace();
            Bukkit.getLogger().severe("Could not find or load map data!");
        }

        //For every player, if they're not allowed online, kick them, otherwise, add them to the player manager
        for (Player player : Bukkit.getOnlinePlayers()) {
            Result res = canJoin(player);
            if (res.isAllowed()) {
                playerManager.addPlayer(createPlayer(player));
            } else {
                player.kickPlayer(res.getMessage());
            }
        }

        setGameState(GameState.QUEUE);

        startLobby();
    }

    /**
     * Clean up
     */
    public void cleanup() {
        if (playerManager != null)
            getPlayerManager().clear();
        if(getMapManager() != null && getMapManager().getWorld() != null) {
            getMapManager().deleteWorld();
        }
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

    public void onDisable() {
    }

    @EventSubscription
    public void onLogin(AsyncPlayerPreLoginEvent e) {
        Result res = canLogin(e.getUniqueId());
        if (!res.isAllowed()) {
            e.disallow(AsyncPlayerPreLoginEvent.Result.KICK_OTHER, res.getMessage());
        }
    }

    @EventSubscription
    public void onJoin(PlayerJoinEvent e) {
        Player player = e.getPlayer();
        Result res = canJoin(player);
        if (res.isAllowed()) {
            T pl = getPlayerManager().getPlayer(player.getUniqueId());
            if(pl == null)
                pl = createPlayer(player);
            pl.setOnline(true);
            playerManager.addPlayer(pl);

            if (getGameState() == GameState.QUEUE) {
                e.setJoinMessage("§7" + player.getName() + "§e has joined (§b" + Bukkit.getOnlinePlayers().size() + "§e/§b" + getMaxPlayers() + "§e)!");
                joinQueue(pl);
            } else {
                joinGame(pl);
            }
        } else {
            player.kickPlayer(res.getMessage());
        }
    }

    @EventSubscription
    public void onLeave(PlayerQuitEvent e) {
        T pl = playerManager.getPlayer(e.getPlayer());
        pl.setOnline(false);
        leaveGame(pl);
    }

    /**
     * Create a game-specific player object
     */
    public abstract T createPlayer(Player player);

    /**
     * Returns whether or not the player is allowed to login
     */
    public abstract Result canLogin(UUID id);

    /**
     * Not sure what the purpose of having both canLogin and canJoin is??
     */
    public abstract Result canJoin(Player player);

    public abstract void joinGame(T player); //Another option might be to put this in PlayerManager

    public abstract void joinQueue(T player);

    //and make PlayerManager either abstract or take a callback parameter
    public abstract void leaveGame(T player);

    /**
     * Start the game
     */
    public abstract void startGame();

    public abstract void startLobby();

    /**
     * End the game
     */
    public abstract void endGame();

    /**
     * Enable the game
     */
    public abstract void enable();

    /**
     * Get the max amount of players allowed to play this game
     */
    public abstract int getMaxPlayers();

}
