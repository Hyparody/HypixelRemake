package net.hypixel.servermanager;

import net.hypixel.config.ServerManagerConfig;

import java.io.File;

public class Start {
    public static void main(String[] args) {
        File cfg = new File("config.json");

        ServerManagerConfig config = ServerManagerConfig.fromFile(cfg);

        ServerManager manager = new ServerManager(config);
        manager.init();

        Runtime.getRuntime().addShutdownHook(new Thread(manager::shutdown));
    }
}
