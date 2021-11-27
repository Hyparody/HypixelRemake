package net.hypixel.servermanager.servers;

import net.hypixel.config.server.InstanceConfig;
import net.hypixel.config.server.MapeditConfig;
import net.hypixel.network.base.server.ServerCreationSettings;
import net.hypixel.network.base.server.ServerType;
import net.hypixel.servermanager.ServerManager;
import net.hypixel.servermanager.SetupException;
import net.hypixel.util.FileUtil;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

public class ManagedMapedit extends ManagedSpigot {
    public ManagedMapedit(ServerManager parent, ServerCreationSettings settings) {
        super(parent, settings);
    }

    @Override
    public ServerType getType() {
        return ServerType.MINI;
    }

    @Override
    public String getName() {
        return "ME" + parent.getNiceName(this);
    }

    @Override
    public void setup() {
        // Make sure spigot was set up successfully
        super.setup();

        // Download Game plugin
        byte[] game = parent.jarManager.getJar("map_edit");
        try (FileOutputStream os = new FileOutputStream(new File(serverDirectory, "plugins/MapEdit.jar"))) {
            os.write(game);
            os.flush();
        } catch (IOException e) {
            throw new SetupException(e);
        }

        // Create instance plugin config
        MapeditConfig config = new MapeditConfig(
                parent.config.masterControlIp, parent.config.masterControlPort, settings.getApiKey(),
                getName(), parent.config.ip, port,
                settings.getMap());
        try {
            FileUtil.saveObjectJson(new File(serverDirectory, "mapedit.json"), config);
        } catch (Exception e) {
            throw new SetupException(e);
        }
    }
}
