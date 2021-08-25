package net.hypixel.gamemanager.lobby;

import lombok.Getter;
import lombok.Setter;
import net.hypixel.config.server.InstanceConfig;
import net.hypixel.config.server.LobbyConfig;
import net.hypixel.gamemanager.GamePlayer;
import net.hypixel.gamemanager.MasterConnectionManager;
import net.hypixel.gamemanager.Server;
import net.hypixel.gamemanager.map.MapData;
import net.hypixel.gamemanager.map.MapManager;
import net.hypixel.gamemanager.scoreboard.BoardManager;
import net.hypixel.gamemanager.scoreboard.SBElement;
import net.hypixel.gamemanager.scoreboard.SBoard;
import net.hypixel.network.base.game.GameState;
import net.ultragrav.serializer.GravSerializer;
import org.bukkit.Bukkit;

import java.io.File;

/**
 * The abstract game class
 *
 * @param <T> Type of Player
 * @param <M> Type of MapData
 */
public abstract class Lobby<T extends GamePlayer, M extends MapData> {
    public LobbyConfig config;
    public LobbyConfig config() {
        return config;
    }

    public static final int MAP_HEIGHT = 80;

    //Managers

    @Getter
    @Setter
    private MapManager<M> mapManager;
    private BoardManager boardManager;

    public MasterConnectionManager connectionManager;


    public void onEnable() {
        // Load the config before calling super.onEnable, since it is required
        File configFile = new File("lobby.json");
        if (configFile.exists()) {
            this.config = LobbyConfig.fromFile(configFile);
        } else {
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

        System.out.println("Enabling Lobby Plugin");

        boardManager = new BoardManager(new SBoard("main", new SBElement("&e&lTODO: Game name")));

        byte[] mapBytes = connectionManager.controller.getMap(config.map).complete().map.map;
        M mapData = MapData.deserialize(new GravSerializer(mapBytes));

        mapManager = new MapManager<>(mapData);


        try { //Call the game enable function
            enable();
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error during enable of " + getClass().getName());
        }
    }

    public abstract void enable();
    public abstract void disable();

    public abstract void mapSetup();

    protected void setScoreboardText(SBElement... elements) {
        SBElement[] els = new SBElement[elements.length + 1];
        els[0] = new SBElement("");
        System.arraycopy(elements, 0, els, 1, elements.length);
        SBoard board = this.boardManager.getDefaultBoard();
        board.clear();
        for (SBElement element : elements) {
            board.addElement(element);
        }
        board.addElement(new SBElement("&ewww.hyparody.net"));
    }
}
