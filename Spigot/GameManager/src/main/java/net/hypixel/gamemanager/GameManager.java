package net.hypixel.gamemanager;

import net.hypixel.config.server.LobbyConfig;
import net.hypixel.gamemanager.cmd.CmdSetrank;
import net.hypixel.gamemanager.listeners.ChatEvent;
import net.hypixel.gamemanager.lobby.Lobbies;
import net.hypixel.gamemanager.lobby.Lobby;
import net.hypixel.gamemanager.lobby.lobbies.main.MainLobby;
import net.hypixel.gamemanager.packet.PacketListener;
import net.hypixel.gamemanager.permission.PermOverride;
import net.hypixel.util.events.EventSubscriptions;
import net.hypixel.util.serialization.SerializationUtils;
import net.ultragrav.asyncworld.GlobalChunkQueue;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class GameManager extends JavaPlugin {
    public static GameManager instance;

    private final List<Object> keepReferencesToThese = new ArrayList<>();

    public Lobby<?, ?> loadedLobby;

    @Override
    public void onLoad() {
        
    }

    @Override
    public void onEnable() {
        SerializationUtils.register();

        instance = this;
        new EventSubscriptions(this);
        new GlobalChunkQueue(this);

        PacketListener.init();

        File file = new File("lobby.json");
        if (file.exists()) {
            LobbyConfig config = LobbyConfig.fromFile(file);

            loadedLobby = Lobbies.createLobby(config.gameType);
            if (loadedLobby == null) {
                System.out.println("ERROR: No lobby class found for type: " + config.gameType);
                return;
            }
            loadedLobby.onEnable();
        }
    }

    public void registerBaseServer(BaseServer<? extends GamePlayer> server) {
        new PermOverride(server);

        new CmdSetrank(server).register();

        keepReferencesToThese.add(new ChatEvent<>(server));
    }

    @Override
    public void onDisable() {
        if (loadedLobby != null)
            loadedLobby.onDisable();
    }
}
