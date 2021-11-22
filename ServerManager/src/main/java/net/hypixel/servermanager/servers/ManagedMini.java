package net.hypixel.servermanager.servers;

import net.hypixel.config.server.InstanceConfig;
import net.hypixel.network.base.server.ServerCreationSettings;
import net.hypixel.network.base.server.ServerType;
import net.hypixel.servermanager.ServerManager;
import net.hypixel.servermanager.SetupException;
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
    public void setup() {
        // Make sure spigot was set up successfully
        super.setup();

        // Download Game plugin
        byte[] game = parent.jarManager.getGamePlugin(settings.getGameType());
        try (FileOutputStream os = new FileOutputStream(new File(serverDirectory, "plugins/" + settings.getGameType().dbName + ".jar"))) {
            os.write(game);
            os.flush();
        } catch (IOException e) {
            throw new SetupException(e);
        }

        // Create instance plugin config
        InstanceConfig config = new InstanceConfig(
                parent.config.masterControlIp, parent.config.masterControlPort, settings.getApiKey(),
                getName(), parent.config.ip, port,
                settings.getGameType(), settings.getGameMode(),
                settings.getMap());
        try {
            FileUtil.saveObjectJson(new File(serverDirectory, "instance.json"), config);
        } catch (Exception e) {
            throw new SetupException(e);
        }

        // Download additional files
        try {
            byte[] dat = parent.jarManager.getAdditional("mini");
            if (dat != null)
                extractAdditional(dat);
        } catch (Exception e) {
            throw new SetupException(e);
        }
        try {
            byte[] dat = parent.jarManager.getAdditional("mini/" + config.gameType.dbName);
            if (dat != null)
                extractAdditional(dat);
        } catch (Exception e) {
            throw new SetupException(e);
        }
    }
}
