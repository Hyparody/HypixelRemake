package net.hypixel.servermanager;

import lombok.RequiredArgsConstructor;
import net.hypixel.config.ServerManagerConfig;
import net.hypixel.network.base.ServerState;
import net.hypixel.network.base.connection.packet.basic.request.RequestIdentifyServerManager;
import net.hypixel.network.base.connection.packet.basic.response.ResponseIdentifyServerManager;
import net.hypixel.network.base.game.GameMode;
import net.hypixel.network.base.game.GameType;
import net.hypixel.servermanager.proxy.ManagedProxy;
import net.hypixel.util.lists.NonCollapsingList;

import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
public class ServerManager {
    private static final char[] ids = "ABCDEFGHIJKLMNOPQRSTUVWXYZ".toCharArray();

    public int identifier = -1;
    public final ServerManagerConfig config;

    public JarManager jarManager;

    public MasterConnectionManager connection;

    private NonCollapsingList<ManagedServer> managedServers = new NonCollapsingList<>();

    public void init() {
        this.connection = new MasterConnectionManager(this);
        try {
            this.connection.init(config);
            this.connection.connect();
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Connection to MasterControl failed, aborting!");
            return;
        }

        System.out.println("Identifying ServerManager...");
        this.connection.request(new RequestIdentifyServerManager(config.serverType, config.serverCount, ServerState.ONLINE, config.ip).<ResponseIdentifyServerManager>setCallback(res -> {
            this.identifier = res.identifier;
            config.ip = res.ip;
            System.out.println("Identified as " + this.identifier + " (" + config.ip + ")");
        }));

        this.jarManager = new JarManager(this);
    }

    /**
     * Create a server
     * @param gameType Null for proxy
     * @param gameMode Null for lobby/proxy
     * @return ManagedServer
     */
    public ManagedServer createServer(GameType gameType, GameMode gameMode) {
        if (getServerCount() >= config.serverCount) return null; // Don't go above capacity
        ManagedServer server;
        switch (config.serverType) {
            case PROXY -> server = new ManagedProxy(this);
            case LOBBY -> server = null; // TODO
            case MINI -> server = null; // TODO
            default -> throw new IllegalStateException("Invalid server type");
        }

        managedServers.addElement(server);

        new Thread(() -> {
            boolean success = server.setup();

            if (!success) {
                // TODO: Handle error
            }
        }).start();

        return server;
    }

    public int getServerCount() {
        int i = 0;
        for (ManagedServer server : managedServers) {
            if (server != null) i++;
        }
        return i;
    }

    public String getNiceName(ManagedServer server) {
        int index = managedServers.indexOf(server);
        if (index == -1) return null;
        return "" + identifier + ids[index];
    }
}
