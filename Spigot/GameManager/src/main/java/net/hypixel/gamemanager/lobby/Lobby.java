package net.hypixel.gamemanager.lobby;

import lombok.Getter;
import lombok.Setter;
import net.hypixel.config.server.InstanceConfig;
import net.hypixel.config.server.LobbyConfig;
import net.hypixel.gamemanager.GameManager;
import net.hypixel.gamemanager.GamePlayer;
import net.hypixel.gamemanager.MasterConnectionManager;
import net.hypixel.gamemanager.Server;
import net.hypixel.gamemanager.map.MapData;
import net.hypixel.gamemanager.map.MapManager;
import net.hypixel.gamemanager.scoreboard.BoardManager;
import net.hypixel.gamemanager.scoreboard.SBElement;
import net.hypixel.gamemanager.scoreboard.SBoard;
import net.hypixel.network.base.connection.packet.basic.request.RequestIdentifyLobby;
import net.hypixel.network.base.game.GameState;
import net.hypixel.network.base.map.HypixelMap;
import net.hypixel.network.base.server.ServerInfo;
import net.hypixel.network.base.server.ServerState;
import net.ultragrav.serializer.GravSerializer;
import net.ultragrav.serializer.compressors.StandardCompressor;
import org.bukkit.Bukkit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;

/**
 * The abstract game class
 *
 * @param <T> Type of Player
 * @param <M> Type of MapData
 */
public abstract class Lobby<T extends GamePlayer, M extends MapData> {
    public Logger logger = LoggerFactory.getLogger("Lobby");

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
        if (!configFile.exists()) throw new IllegalStateException("No lobby.json file found!"); // Unreachable due to GameManager#onEnable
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

        connectionManager.request(new RequestIdentifyLobby(
                new ServerInfo(config.name, config.ip, config.port),
                config.gameType, ServerState.ONLINE
        ));

        logger.debug("Starting connection polling loop");
        connectionManager.autoPoll();

        logger.info("Enabling Lobby Plugin");

        boardManager = new BoardManager(new SBoard("main", new SBElement("&e&lTODO: Game name")));

        HypixelMap map = connectionManager.controller.getMap(config.map).complete().map;
        byte[] mapBytes = StandardCompressor.instance.decompress(map.map);
        M mapData = MapData.deserialize(new GravSerializer(mapBytes));

        mapManager = new MapManager<>(mapData);

        try { //Call the game enable function
            enable();
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error during enable of " + getClass().getName());
        }
    }

    public void onDisable() {
        disable();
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
