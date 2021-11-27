package net.hypixel.mapedit;

import net.hypixel.config.server.MapeditConfig;
import net.hypixel.gamemanager.GamePlayer;
import net.hypixel.gamemanager.Server;
import net.hypixel.gamemanager.game.Game;
import net.hypixel.gamemanager.game.Result;
import net.hypixel.gamemanager.map.MapFile;
import net.hypixel.gamemanager.map.creator.MapDataCreator;
import net.hypixel.gamemanager.scoreboard.HypixelBoardManager;
import net.hypixel.gamemanager.scoreboard.SBElement;
import net.hypixel.mapedit.cmd.CmdMapdata;
import net.hypixel.mapedit.map.MapEditMapData;
import net.hypixel.mapedit.map.MapEditMapParser;
import net.hypixel.network.base.server.ServerInfo;
import net.hypixel.network.base.server.ServerState;
import net.hypixel.network.packet.basic.request.RequestIdentifyMapedit;
import net.hypixel.network.packet.map.response.ResponseMap;
import net.hypixel.player.PermissionLevel;
import net.hypixel.util.timings.TimingManager;
import net.ultragrav.serializer.GravSerializer;
import net.ultragrav.serializer.compressors.StandardCompressor;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.io.File;
import java.util.UUID;

public class MapEdit extends Server<GamePlayer, MapEditMapData, MapEditMapManager> {
    public MapeditConfig config;
    public MapeditConfig config() {
        return config;
    }

    public byte[] mapBytes = null;

    public String mapName;
    public String mapDisplayName;

    @Override
    public void onEnable() {
        File configFile = new File("mapedit.json");
        if (!configFile.exists()) throw new IllegalStateException("No mapedit.json found!");
        // Load the config before calling super.onEnable, since it is required
        this.config = MapeditConfig.fromFile(configFile);

        getLogger().info("Calling super.onEnable");
        super.onEnable();

        getLogger().info("Downloading map...");
        ResponseMap map = connectionManager.controller.getMap(config.map).complete();
        this.mapBytes = StandardCompressor.instance.decompress(map.map.map);
        getLogger().info("Map downloaded.");

        TimingManager.startTiming("map.data.deserialize");
        MapFile mapFile = new MapFile(new GravSerializer(this.mapBytes));
        TimingManager.endTiming("map.data.deserialize");
        getLogger().info("Map deserialized");

        setMapManager(createMapManager(mapFile));

        this.mapName = config.map;
        this.mapDisplayName = getMapManager().getData().getName();

        getLogger().info("Created MapManager");

        boardManager = new HypixelBoardManager<>(this, "MapEdit");
        setScoreboardText(
                new SBElement<>("").setTextGetter(() -> "Map Name: &a" + mapName),
                new SBElement<>("").setTextGetter(() -> "Display Name: &a" + mapDisplayName)
        );

        getLogger().info("Creating world!");
        getMapManager().createWorld(Game.MAP_HEIGHT);

        getLogger().info("Registering commands!");
        new CmdMapdata(this).register();

        getLogger().info("Identifying!");
        identifyInstance();
    }

    @Override
    public void onDisable() {
        super.onDisable();
    }

    @Override
    public MapEditMapManager createMapManager(MapFile mapFile) {
        return new MapEditMapManager(new MapEditMapParser(), mapFile);
    }

    @Override
    public Result canLogin(UUID id) {
        return Result.ALLOW;
    }

    @Override
    public Result canJoin(Player player) {
        return Result.ALLOW;
    }

    @Override
    public void joinServer(GamePlayer player) {
        if (!PermissionLevel.ADMIN.inherits(player.getPermissionLevel())) {
            player.getPlayer().kickPlayer("not_allowed");
            return;
        }

        player.getPlayer().setGameMode(GameMode.CREATIVE);
        player.getPlayer().teleport(new Location(mapManager.getWorld().getBukkitWorld(), 0, 100, 0));
    }

    @Override
    public void leaveServer(GamePlayer player) {

    }

    @Override
    public GamePlayer createPlayer(Player player) {
        return new GamePlayer(player);
    }

    private void identifyInstance() {
        connectionManager.client.request(
                new RequestIdentifyMapedit(
                        new ServerInfo(
                                config.name,
                                config.ip,
                                config.port
                        ),
                        ServerState.ONLINE,
                        config.map
                )
        );
    }
}
