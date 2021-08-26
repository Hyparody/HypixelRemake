package net.hypixel.servermanager.servers;

import net.hypixel.config.server.LobbyConfig;
import net.hypixel.network.base.server.ServerCreationSettings;
import net.hypixel.servermanager.ManagedServer;
import net.hypixel.servermanager.ServerManager;
import net.hypixel.util.FileUtil;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;

public abstract class ManagedSpigot extends ManagedServer {
    public ManagedSpigot(ServerManager parent, ServerCreationSettings settings) {
        super(parent, settings);
    }

    @Override
    public String getShutdownCommand() {
        return "stop";
    }

    @Override
    public boolean setup() {
        // Make sure jar was downloaded successfully
        if (!super.setup()) return false;

        // Download GameManager plugin
        byte[] gameManager = parent.jarManager.getGameManager();

        new File(serverDirectory, "plugins").mkdirs();
        try (FileOutputStream os = new FileOutputStream(new File(serverDirectory, "plugins/GameManager.jar"))) {
            os.write(gameManager);
            os.flush();
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }

        // Create minecraft config
        try {
            Properties properties = new Properties();
            properties.setProperty("spawn-protection", "0");
            properties.setProperty("allow-nether", "false");
            properties.setProperty("gamemode", "0");
            properties.setProperty("enable-query", "false");
            properties.setProperty("spawn-animals", "false");
            properties.setProperty("spawn-monsters", "false");
            properties.setProperty("pvp", "true");
            properties.setProperty("server-port", "" + port);
            properties.setProperty("server-ip", parent.config.ip);
            properties.setProperty("online-mode", "false");
            properties.store(new FileOutputStream(new File(serverDirectory, "server.properties")), "HyParody Server Properties");
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }

        // Agree to the EULA
        try {
            FileUtil.writeString(new File(serverDirectory, "eula.txt"), "eula=true");
        } catch(Exception e) {
            e.printStackTrace();
            return false;
        }

        return true;
    }
}
