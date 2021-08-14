package net.hypixel.gamemanager.lobby;

import lombok.Getter;
import lombok.Setter;
import net.hypixel.config.server.InstanceConfig;
import net.hypixel.config.server.LobbyConfig;
import net.hypixel.gamemanager.GamePlayer;
import net.hypixel.gamemanager.Server;
import net.hypixel.gamemanager.map.MapData;
import net.hypixel.gamemanager.map.MapManager;
import net.hypixel.gamemanager.scoreboard.SBElement;
import net.hypixel.network.base.game.GameState;

import java.io.File;

/**
 * The abstract game class
 *
 * @param <T> Type of Player
 * @param <M> Type of MapData
 */
public abstract class Lobby<T extends GamePlayer, M extends MapData, MM extends MapManager<M>> extends Server<T, M, MM> {
    public LobbyConfig config;
    public LobbyConfig config() {
        return config;
    }

    public static final int MAP_HEIGHT = 80;

    @Getter
    @Setter
    private GameState gameState = GameState.QUEUE;

    @Getter
    @Setter
    private MM mapManager;


    public void onEnable() {
        // Load the config before calling super.onEnable, since it is required
        this.config = LobbyConfig.fromFile(new File("config.json"));

        super.onEnable();
        System.out.println("Enabling Lobby Plugin");

        try { //Call the game enable function
            enable();
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error during enable of " + getClass().getName());
        }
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
        SBElement[] els = new SBElement[elements.length + 1];
        els[0] = new SBElement("");
        System.arraycopy(elements, 0, els, 1, elements.length);
        super.setScoreboardText(els);
    }
}
