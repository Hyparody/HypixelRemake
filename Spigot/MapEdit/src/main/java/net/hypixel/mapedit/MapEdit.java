package net.hypixel.mapedit;

import net.hypixel.config.server.InstanceConfig;
import net.hypixel.config.server.ServerConfig;
import net.hypixel.gamemanager.GamePlayer;
import net.hypixel.gamemanager.Server;
import net.hypixel.gamemanager.game.Game;
import net.hypixel.gamemanager.game.Result;
import net.hypixel.gamemanager.map.MapFile;
import net.hypixel.gamemanager.scoreboard.HypixelBoardManager;
import net.hypixel.mapedit.map.MapEditMapData;
import net.hypixel.mapedit.map.MapEditMapParser;
import net.hypixel.util.events.EventSubscriptions;
import net.hypixel.util.tasks.Scheduler;
import org.bukkit.entity.Player;

import java.io.File;
import java.util.UUID;

public class MapEdit extends Server<GamePlayer, MapEditMapData, MapEditMapManager> {
    public InstanceConfig config;

    public InstanceConfig config() {
        return config;
    }

    @Override
    public void onEnable() {
        File configFile = new File("instance.json");
        if (!configFile.exists()) throw new IllegalStateException("No instance.json found!");
        // Load the config before calling super.onEnable, since it is required
        this.config = InstanceConfig.fromFile(configFile);

        // TODO: MapEdit commands

        super.onEnable();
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

    }

    @Override
    public void leaveServer(GamePlayer player) {

    }

    @Override
    public GamePlayer createPlayer(Player player) {
        return new GamePlayer(player);
    }
}
