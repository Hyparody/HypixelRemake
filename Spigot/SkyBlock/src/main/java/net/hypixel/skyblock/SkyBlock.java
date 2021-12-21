package net.hypixel.skyblock;

import net.hypixel.config.server.InstanceConfig;
import net.hypixel.config.server.ServerConfig;
import net.hypixel.gamemanager.Server;
import net.hypixel.gamemanager.game.Game;
import net.hypixel.gamemanager.game.Result;
import net.hypixel.gamemanager.map.MapFile;
import net.hypixel.gamemanager.map.MapManager;
import net.hypixel.gamemanager.scoreboard.HypixelBoardManager;
import net.hypixel.network.subscriptions.RequestSubscriptions;
import net.hypixel.skyblock.map.SkyBlockMapData;
import net.hypixel.skyblock.map.SkyBlockMapParser;
import net.hypixel.util.events.EventSubscriptions;
import net.hypixel.util.tasks.Scheduler;
import org.bukkit.entity.Player;

import java.io.File;
import java.util.UUID;

public class SkyBlock extends Server<SkyBlockPlayer, SkyBlockMapData, MapManager<SkyBlockMapData>> {
    public InstanceConfig config;
    public InstanceConfig config() {
        return config;
    }

    public void onEnable() {
        File configFile = new File("instance.json");
        if (!configFile.exists()) throw new IllegalStateException("No instance.json found!");
        // Load the config before calling super.onEnable, since it is required
        this.config = InstanceConfig.fromFile(configFile);

        super.onEnable();
        System.out.println("Enabling SkyBlock Plugin");

        boardManager = new HypixelBoardManager<>(this, config.gameType.cleanName.toUpperCase());

//        identifyInstance(); // TODO: Move somewhere else?

        EventSubscriptions.instance.subscribe(this, SkyBlock.class);
        RequestSubscriptions.getInstance().subscribe(this);

        Scheduler.scheduleSyncRepeatingTaskT(this::update, 0, 1);
    }

    @Override
    public MapManager<SkyBlockMapData> createMapManager(MapFile mapFile) {
        return new MapManager<>(new SkyBlockMapParser(), mapFile);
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
    public void joinServer(SkyBlockPlayer player) {

    }

    @Override
    public void leaveServer(SkyBlockPlayer player) {

    }

    @Override
    public SkyBlockPlayer createPlayer(Player player) {
        return new SkyBlockPlayer(player, this);
    }
}
