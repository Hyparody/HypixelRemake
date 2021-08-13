package net.hypixel.servermanager;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.hypixel.config.ServerManagerConfig;
import net.hypixel.network.base.ServerState;
import net.hypixel.network.base.connection.packet.basic.request.RequestIdentifyServerManager;
import net.hypixel.network.base.connection.packet.basic.response.ResponseIdentifyServerManager;
import net.hypixel.network.base.game.GameMode;
import net.hypixel.network.base.game.GameType;
import net.hypixel.servermanager.servers.ManagedLobby;
import net.hypixel.servermanager.servers.ManagedMini;
import net.hypixel.servermanager.servers.ManagedProxy;
import net.hypixel.util.lists.NonCollapsingList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RequiredArgsConstructor
public class ServerManager {
    private static final char[] ids = "ABCDEFGHIJKLMNOPQRSTUVWXYZ".toCharArray();

    public Logger logger = LoggerFactory.getLogger("ServerManager");

    public int identifier = -1;
    public final ServerManagerConfig config;

    public JarManager jarManager;

    public MasterConnectionManager connection;

    private NonCollapsingList<ManagedServer> managedServers = new NonCollapsingList<>();

    public void init() {
        logger.info("Starting up...");
        logger.debug("Creating MasterConnectionManager");
        this.connection = new MasterConnectionManager(this);
        try {
            logger.debug("Initializing connection...");
            this.connection.init(config);
            logger.debug("Connecting to MasterControl...");
            this.connection.connect();
            logger.debug("Connection established!");
        } catch (Exception e) {
            e.printStackTrace();
            logger.error("Connection to MasterControl failed, aborting!");
            return;
        }

        logger.info("Identifying ServerManager...");
        this.connection.request(new RequestIdentifyServerManager(config.serverType, config.serverCount, ServerState.ONLINE, config.ip).<ResponseIdentifyServerManager>setCallback(res -> {
            this.identifier = res.identifier;
            config.ip = res.ip;
            logger.info("Identified as " + this.identifier + " (" + config.ip + ")");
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
            case LOBBY -> server = new ManagedLobby(this, gameType);
            case MINI -> server = new ManagedMini(this, gameType, gameMode);
            default -> throw new IllegalStateException("Invalid server type");
        }

        managedServers.addElement(server);

        new Thread(() -> {
            boolean success = server.setup();

            if (!success) {
                logger.error("Fatal error while creating server!");
                return;
            }

            server.start();
        }).start();

        return server;
    }

    public boolean deleteServer(ManagedServer server) {
        return managedServers.remove(server);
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
