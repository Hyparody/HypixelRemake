package net.hypixel.servermanager.servers;

import net.hypixel.config.server.LobbyConfig;
import net.hypixel.network.base.server.ServerType;
import net.hypixel.network.base.game.GameType;
import net.hypixel.servermanager.ServerManager;
import net.hypixel.util.FileUtil;

import java.io.File;

public class ManagedLobby extends ManagedSpigot {
    private GameType gameType;

    public ManagedLobby(ServerManager parent, GameType gameType) {
        super(parent);

        this.gameType = gameType;
    }

    @Override
    public ServerType getType() {
        return ServerType.LOBBY;
    }

    @Override
    public String getName() {
        return (gameType == null ? "" : gameType.dbName.toLowerCase()) + "lobby" + parent.getNiceName(this);
    }

    @Override
    public boolean setup() {
        // Make sure jar + GameManager was downloaded successfully
        if (!super.setup()) return false;

        // Create instance plugin config
        LobbyConfig config = new LobbyConfig(
                parent.config.masterControlIp, parent.config.masterControlPort, parent.config.masterControlKey,
                getName(), parent.config.ip, port,
                gameType
        );
        try {
            FileUtil.saveObjectJson(new File(serverDirectory, "config.json"), config);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }

        return true;
    }
}
