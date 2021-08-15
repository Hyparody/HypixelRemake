package net.hypixel.servermanager.servers;

import net.hypixel.config.server.InstanceConfig;
import net.hypixel.network.base.server.ServerType;
import net.hypixel.network.base.game.GameMode;
import net.hypixel.network.base.game.GameType;
import net.hypixel.servermanager.ServerManager;
import net.hypixel.util.FileUtil;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

public class ManagedMini extends ManagedSpigot {
    private GameType gameType;
    private GameMode gameMode;

    public ManagedMini(ServerManager parent, GameType gameType, GameMode gameMode) {
        super(parent);

        this.gameType = gameType;
        this.gameMode = gameMode;
    }

    @Override
    public ServerType getType() {
        return ServerType.MINI;
    }

    @Override
    public String getName() {
        return "m" + parent.getNiceName(this);
    }

    @Override
    public boolean setup() {
        // Make sure jar + GameManager was downloaded successfully
        if (!super.setup()) return false;

        // Download Game plugin
        byte[] game = parent.jarManager.getGamePlugin(gameType);
        try (FileOutputStream os = new FileOutputStream(new File(serverDirectory, "plugins/" + gameType.dbName + ".jar"))) {
            os.write(game);
            os.flush();
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }

        // Create instance plugin config
        InstanceConfig config = new InstanceConfig(
                parent.config.masterControlIp, parent.config.masterControlPort, parent.config.masterControlKey,
                getName(), parent.config.ip, port,
                gameType, gameMode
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
