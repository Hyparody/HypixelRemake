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
}
