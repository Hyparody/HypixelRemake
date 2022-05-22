package net.hypixel.servermanager.servers;

import net.hypixel.network.base.server.ServerCreationSettings;
import net.hypixel.servermanager.ManagedServer;
import net.hypixel.servermanager.ServerManager;
import net.hypixel.servermanager.SetupException;
import net.hypixel.util.FileUtil;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;

public abstract class ManagedSpigot extends ManagedServer {
    private static final String SPIGOT_CONFIG =
            "config-version: 11\n" +
                    "settings:\n" +
                    "  bungeecord: true\n" +
                    "advancements:\n" +
                    "  disabled:\n" +
                    "  - '*'\n";
    private static final String DEBUG_SPIGOT_CONFIG =
            "config-version: 11\n" +
                    "settings:\n" +
                    "  bungeecord: true\n" +
                    "  timeout-time: 100000000\n" +
                    "advancements:\n" +
                    "  disabled:\n" +
                    "  - '*'\n";

    public ManagedSpigot(ServerManager parent, ServerCreationSettings settings) {
        super(parent, settings);
    }

    @Override
    public String getShutdownCommand() {
        return "stop";
    }

    @Override
    public void setup() {
        // Make sure jar was downloaded successfully
        super.setup();

        // Download GameManager plugin
        byte[] gameManager = parent.jarManager.getGameManager();

        new File(serverDirectory, "plugins").mkdirs();
        try (FileOutputStream os = new FileOutputStream(new File(serverDirectory, "plugins/GameManager.jar"))) {
            os.write(gameManager);
            os.flush();
        } catch (IOException e) {
            throw new SetupException(e);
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
            throw new SetupException(e);
        }

        // Create spigot config (to correct BungeeCord UUIDs)
        try {
            FileUtil.writeString(new File(serverDirectory, "spigot.yml"), parent.development ? DEBUG_SPIGOT_CONFIG : SPIGOT_CONFIG);
        } catch (Exception e) {
            throw new SetupException(e);
        }

        // Agree to the EULA
        try {
            FileUtil.writeString(new File(serverDirectory, "eula.txt"), "eula=true");
        } catch (Exception e) {
            throw new SetupException(e);
        }
    }

    @Override
    protected void handleLog(String line) {
        super.handleLog(line);
        if (line.contains("Done") && line.endsWith("! For help, type \"help\" or \"?\"")) {
            logger.info("Server startup complete!");
        }
    }
}
