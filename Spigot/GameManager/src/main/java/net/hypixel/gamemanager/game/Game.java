package net.hypixel.gamemanager.game;

import lombok.Getter;
import lombok.Setter;
import net.hypixel.gamemanager.HypixelPlayer;
import net.hypixel.gamemanager.Server;
import net.hypixel.gamemanager.map.MapData;
import net.hypixel.gamemanager.map.MapManager;
import net.hypixel.gamemanager.scoreboard.SBElement;
import net.hypixel.network.base.game.GameState;
import net.hypixel.util.events.EventSubscriptions;
import net.hypixel.util.timings.TimingManager;
import net.ultragrav.asyncworld.schematics.Schematic;
import net.ultragrav.serializer.GravSerializer;
import net.ultragrav.serializer.compressors.StandardCompressor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * The abstract game class
 *
 * @param <T> Type of Player
 * @param <M> Type of MapData
 */
@Getter
public abstract class Game<T extends HypixelPlayer, M extends MapData> extends Server<T, M> {
    public static final int MAP_HEIGHT = 80;

    @Setter
    private GameState gameState = GameState.QUEUE;

    @Setter
    private MapManager<M> mapManager;

    public void onEnable() {
        super.onEnable();
        System.out.println("Enabling Game Plugin");

        //Subscribe to events (for player joins/quits)
        EventSubscriptions.instance.subscribe(this, Game.class);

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
        getPlayerManager().clear();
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
                getPlayerManager().addPlayer(createPlayer(player));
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
        if (getPlayerManager() != null)
            getPlayerManager().clear();
        if (getMapManager() != null && getMapManager().getWorld() != null) {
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

    @Override
    public void joinServer(T player) {
        if (getGameState() == GameState.QUEUE) {
            broadcast("§7" + player.getName() + "§e has joined (§b" + Bukkit.getOnlinePlayers().size() + "§e/§b" + getMaxPlayers() + "§e)!");
            joinQueue(player);
        } else {
            joinGame(player);
        }
    }

    @Override
    public void leaveServer(T player) {
        leaveGame(player);
    }

    /**
     * Create a game-specific player object
     */
    public abstract T createPlayer(Player player);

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

    @Override
    protected void setScoreboardText(SBElement... elements) {
        SBElement[] els = new SBElement[elements.length + 2];
        els[0] = new SBElement("&7" + new SimpleDateFormat("MM/dd/yy").format(new Date(System.currentTimeMillis())) + " &8m1A");
        els[1] = new SBElement("");
        System.arraycopy(elements, 0, els, 1, elements.length);
        super.setScoreboardText(els);
    }
}
