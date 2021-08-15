package net.hypixel.servermanager;

import net.hypixel.config.ServerManagerConfig;
import net.hypixel.network.base.server.ServerType;

import java.io.File;

public class Start {
    public static void main(String[] args) {
        File cfg = new File("config.json");

        ServerManagerConfig config = ServerManagerConfig.fromFile(cfg);

        new ServerManager(config).init();
    }

    private static int defaultCount(ServerType type) {
        if (type == ServerType.MINI) return 15;
        if (type == ServerType.LOBBY) return 3;
        return 1;
    }
}
