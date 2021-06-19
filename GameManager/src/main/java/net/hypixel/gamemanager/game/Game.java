package net.hypixel.gamemanager.game;

import lombok.Getter;
import net.hypixel.gamemanager.HypixelPlayer;
import net.hypixel.gamemanager.PlayerManager;
import net.hypixel.gamemanager.map.MapData;
import net.hypixel.gamemanager.map.MapDataPoint;
import net.hypixel.gamemanager.map.MapManager;
import net.ultragrav.serializer.GravSerializer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.UUID;

@Getter
public abstract class Game<T extends HypixelPlayer, M extends MapData> extends JavaPlugin {
    private PlayerManager<T> playerManager;
    private MapManager<M> mapManager;

    public void onEnable() {
        System.out.println("Enabling Game Plugin");

        playerManager = new PlayerManager<>();
        try {
            M mapData = MapData.deserialize(new GravSerializer(new FileInputStream(getMapDataFile())));
            mapManager = new MapManager<>(mapData);
        } catch (IOException e) {
            e.printStackTrace();
            Bukkit.getLogger().severe("Could not find or load map data!");
        }

        Bukkit.getPluginManager().registerEvents(new Listener() {
            @EventHandler
            public void onLogin(AsyncPlayerPreLoginEvent e) {
                Result res = canLogin(e.getUniqueId());
                if (!res.isAllowed()) {
                    e.disallow(AsyncPlayerPreLoginEvent.Result.KICK_OTHER, res.getMessage());
                }
            }

            @EventHandler
            public void onJoin(PlayerJoinEvent e) {
                Player player = e.getPlayer();
                Result res = canJoin(player);
                if (res.isAllowed()) {
                    T pl = createPlayer(player);
                    playerManager.addPlayer(pl);
                    e.setJoinMessage("§7" + player.getName() + "§e has joined (§b" + Bukkit.getOnlinePlayers().size() + "§e/§b" + getMaxPlayers() + "§e)!");
                } else {
                    player.kickPlayer(res.getMessage());
                }
            }
        }, this);
        for (Player player : Bukkit.getOnlinePlayers()) {
            Result res = canJoin(player);
            if (res.isAllowed()) {
                playerManager.addPlayer(createPlayer(player));
            } else {
                player.kickPlayer(res.getMessage());
            }
        }
        System.out.println("Calling enable");
        enable();
    }

    public File getMapDataFile() {
        return new File(""); //TODO
    }

    public void onDisable() {

    }

    public abstract T createPlayer(Player player);

    public abstract Result canLogin(UUID id);

    public abstract Result canJoin(Player player);

    public abstract void enable();

    public abstract int getMaxPlayers();
}
