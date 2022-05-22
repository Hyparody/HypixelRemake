package net.hypixel.servermanager;

import lombok.RequiredArgsConstructor;
import net.hypixel.config.ServerManagerConfig;
import net.hypixel.constants.ExitCodes;
import net.hypixel.network.base.server.ServerCreationSettings;
import net.hypixel.network.base.server.ServerState;
import net.hypixel.network.packet.basic.request.RequestIdentifyServerManager;
import net.hypixel.network.packet.basic.response.ResponseIdentifyServerManager;
import net.hypixel.network.packet.servermanager.response.ResponseUpdateServerManager;
import net.hypixel.servermanager.servers.ManagedLobby;
import net.hypixel.servermanager.servers.ManagedMapedit;
import net.hypixel.servermanager.servers.ManagedMini;
import net.hypixel.servermanager.servers.ManagedProxy;
import net.hypixel.servermanager.util.AvailablePortFinder;
import net.hypixel.util.FileUtil;
import net.hypixel.util.lists.NonCollapsingList;
import net.ultragrav.utils.lists.LockingList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;

@RequiredArgsConstructor
public class ServerManager {
    private static final char[] ids = "ABCDEFGHIJKLMNOPQRSTUVWXYZ".toCharArray();

    public Logger logger = LoggerFactory.getLogger("ServerManager");

    public int identifier = -1;
    public boolean development = false;
    public final ServerManagerConfig config;

    public JarManager jarManager;

    public MasterConnectionManager connection;

    private final NonCollapsingList<ManagedServer> managedServers = new NonCollapsingList<>();

    private final LockingList<Integer> availablePorts = new LockingList<>();
    private final LockingList<Integer> debugPorts = new LockingList<>();

    private boolean markedForShutdown = false;

    public void init() {
        logger.info("Starting up...");
        logger.debug("Cleaning up...");
        File serversDir = new File("servers");
        FileUtil.recursiveDelete(serversDir);
        logger.debug("Servers directory cleaned");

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

        logger.info("Begin connection polling loop");
        this.connection.autoPoll();

        if (this.update()) {
            this.connection.end();
            System.exit(ExitCodes.UPDATED);
            return;
        }

        logger.info("Identifying ServerManager...");
        this.connection.request(new RequestIdentifyServerManager(config.serverType, config.serverCount, ServerState.ONLINE, config.ip).<ResponseIdentifyServerManager>setCallback(res -> {
            this.identifier = res.identifier;
            config.ip = res.ip;
            this.development = res.development;
            logger.info("Identified as " + this.identifier + " (" + config.ip + ")");

            if (development) {
                new Thread(() -> {
                    for (int i = 2000; i < 10000; i++) {
                        if (debugPorts.contains(i)) continue;
                        if (AvailablePortFinder.available(i)) {
                            debugPorts.add(i);
                        }
                    }
                }).start();
            }
        }));

        this.jarManager = new JarManager(this);

        new Thread(() -> {
            for (int i = 30000; i < 35000; i++) {
                if (availablePorts.contains(i)) continue;
                if (AvailablePortFinder.available(i)) {
                    availablePorts.add(i);
                }
            }

            // Find debug ports. TODO: Possibly do this after identification so we only do it if development is true
            for (int i = 2000; i < 7000; i++) {
                if (debugPorts.contains(i)) continue;
                if (AvailablePortFinder.available(i)) {
                    debugPorts.add(i);
                }
            }
        }, "Port Scanner").start();
    }

    public NonCollapsingList<ManagedServer> getManagedServers() {
        return managedServers;
    }

    public int getAvailablePort() {
        if (availablePorts.isEmpty()) {
            for (int i = 30000; i < 35000; i++) {
                if (AvailablePortFinder.available(i))
                    return i;
            }
        } else {
            while (!availablePorts.isEmpty()) {
                int port = availablePorts.remove(0);
                if (AvailablePortFinder.available(port))
                    return port;
            }
        }
        return -1;
    }

    public int getAvailableDebugPort() {
        if (debugPorts.isEmpty()) {
            for (int i = 2000; i < 7000; i++) {
                if (AvailablePortFinder.available(i))
                    return i;
            }
        } else {
            while (!debugPorts.isEmpty()) {
                int port = debugPorts.remove(0);
                if (AvailablePortFinder.available(port))
                    return port;
            }
        }
        return -1;
    }

    /**
     * Create a server
     *
     * @param settings Server creation settings
     * @return ManagedServer
     */
    public ManagedServer createServer(ServerCreationSettings settings) {
        if (getServerCount() >= config.serverCount) return null; // Don't go above capacity
        ManagedServer server = switch (settings.getServerType()) {
            case PROXY -> new ManagedProxy(this, settings);
            case LOBBY -> new ManagedLobby(this, settings);
            case MINI -> new ManagedMini(this, settings);
            case MAP_EDIT -> new ManagedMapedit(this, settings);
        };

        managedServers.addElement(server);

        new Thread(() -> {
            try {
                server.setup();
            } catch (SetupException ex) {
                logger.error("Fatal error while creating server!", ex.getCause());
                return;
            }

            server.start();
        }).start();

        return server;
    }

    public boolean deleteServer(ManagedServer server) {
        if (!availablePorts.contains(server.port))
            availablePorts.add(server.port);
        boolean removed = managedServers.remove(server);
        if (markedForShutdown && managedServers.isEmpty()) shutdown0();
        return removed;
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

    public void shutdown() {
        this.markedForShutdown = true;

        for (ManagedServer server : managedServers) {
            if (server == null) continue;
            server.stop();
        }
    }

    private void shutdown0() {
        this.connection.end();
    }

    private boolean update() {
        File jar = new File(getClass().getProtectionDomain().getCodeSource().getLocation().getPath());
        ResponseUpdateServerManager response = this.connection.controller.updateServerManager(FileUtil.simpleHash(jar)).join();
        if (!response.update) return false;
        FileUtil.write(jar, response.data);
        return true;
    }
}
