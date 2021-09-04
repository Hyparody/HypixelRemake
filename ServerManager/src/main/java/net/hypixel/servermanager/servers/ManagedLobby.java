package net.hypixel.servermanager.servers;

import net.hypixel.config.server.LobbyConfig;
import net.hypixel.network.base.server.ServerCreationSettings;
import net.hypixel.network.base.server.ServerType;
import net.hypixel.network.base.game.GameType;
import net.hypixel.servermanager.ServerManager;
import net.hypixel.util.FileUtil;

import java.beans.JavaBean;
import java.io.File;

public class ManagedLobby extends ManagedSpigot {
    public ManagedLobby(ServerManager parent, ServerCreationSettings settings) {
        super(parent, settings);
    }

    @Override
    public ServerType getType() {
        return ServerType.LOBBY;
    }

    @Override
    public String getName() {
        return (settings.getGameType() == null ? "" : settings.getGameType().dbName.toLowerCase())
                + "L" + parent.getNiceName(this);
        JavaBean
    }

    @Override
    public boolean setup() {
        // Make sure jar + GameManager was downloaded successfully
        if (!super.setup()) return false;

        // Create instance plugin config
        LobbyConfig config = new LobbyConfig(
                parent.config.masterControlIp, parent.config.masterControlPort, settings.getApiKey(),
                getName(), parent.config.ip, port,
                settings.getGameType(), settings.getMap()
        );
        try {
            FileUtil.saveObjectJson(new File(serverDirectory, "lobby.json"), config);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }

        return true;
    }
}
