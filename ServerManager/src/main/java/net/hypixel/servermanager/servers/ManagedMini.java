package net.hypixel.servermanager.servers;

import net.hypixel.config.server.InstanceConfig;
import net.hypixel.network.base.server.ServerCreationSettings;
import net.hypixel.network.base.server.ServerType;
import net.hypixel.network.base.game.GameMode;
import net.hypixel.network.base.game.GameType;
import net.hypixel.servermanager.ServerManager;
import net.hypixel.util.FileUtil;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

public class ManagedMini extends ManagedSpigot {
    public ManagedMini(ServerManager parent, ServerCreationSettings settings) {
        super(parent, settings);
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
        byte[] game = parent.jarManager.getGamePlugin(settings.getGameType());
        try (FileOutputStream os = new FileOutputStream(new File(serverDirectory, "plugins/" + settings.getGameType().dbName + ".jar"))) {
            os.write(game);
            os.flush();
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }

        // Create instance plugin config
        InstanceConfig config = new InstanceConfig(
                parent.config.masterControlIp, parent.config.masterControlPort, settings.getApiKey(),
                getName(), parent.config.ip, port,
                settings.getGameType(), settings.getGameMode() // TODO: Map
        );
        try {
            FileUtil.saveObjectJson(new File(serverDirectory, "instance.json"), config);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }

        return true;
    }
}
