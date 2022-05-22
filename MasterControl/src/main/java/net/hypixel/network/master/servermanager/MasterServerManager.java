package net.hypixel.network.master.servermanager;

import net.hypixel.network.master.MasterControl;
import net.hypixel.network.master.servermanager.cmd.CmdShutdown;
import net.hypixel.network.packet.basic.request.RequestIdentifyServerManager;
import net.hypixel.network.packet.basic.response.ResponseIdentifyServerManager;
import net.hypixel.network.packet.servermanager.request.RequestGetJar;
import net.hypixel.network.packet.servermanager.request.RequestUpdateServerManager;
import net.hypixel.network.packet.servermanager.request.RequestVerifyJar;
import net.hypixel.network.packet.servermanager.response.ResponseGetJar;
import net.hypixel.network.packet.servermanager.response.ResponseUpdateServerManager;
import net.hypixel.network.packet.servermanager.response.ResponseVerifyJar;
import net.hypixel.network.base.server.ServerCreationSettings;
import net.hypixel.network.base.server.ServerInfo;
import net.hypixel.network.base.server.ServerType;
import net.hypixel.network.master.connection.MasterRequestSubscription;
import net.hypixel.network.master.connection.MasterRequestSubscriptions;
import net.hypixel.network.master.connection.ServerConnection;
import net.hypixel.network.master.event.MasterEventHandler;
import net.hypixel.network.master.event.MasterEvents;
import net.hypixel.network.master.event.ServerManagerDisconnectEvent;
import net.hypixel.network.master.servermanager.cmd.CmdReloadjars;
import net.hypixel.network.master.servermanager.cmd.CmdServer;
import net.hypixel.util.lists.NonCollapsingList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.InetSocketAddress;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class MasterServerManager {
    public Logger logger = LoggerFactory.getLogger("ServerManager");

    public MasterJarManager jarManager;

    private final NonCollapsingList<ServerManager> serverManagers = new NonCollapsingList<>();

    private List<AwaitingServer> queuedServers = new ArrayList<>();

    public MasterServerManager() {
        logger.info("Initializing MasterServerManager...");
        MasterRequestSubscriptions.getInstance().subscribe(this);
        MasterEvents.getInstance().subscribe(this, MasterServerManager.class);

        logger.debug("Creating JarManager");
        this.jarManager = new MasterJarManager();

        new CmdServer().register();
        new CmdShutdown().register();
        new CmdReloadjars(this).register();
    }

    private ServerManager findFirstAvailable(ServerType type) {
        logger.debug("Looking for server of type: " + type);
        for (ServerManager serverManager : serverManagers) {
            logger.debug("Checking serverManager: " + serverManager);
            if (!serverManager.canCreate(type)) continue;
            logger.debug("Same type");
            if (serverManager.capacity > serverManager.servers) {
                return serverManager;
            }
            logger.debug("Insufficent capacity: " + serverManager.servers + "/" + serverManager.capacity);
        }
        return null;
    }

    public List<ServerManager> getServerManagers() {
        return new ArrayList<>(serverManagers);
    }

    /**
     * Create a proxy
     * May complete with null if no ServerManager can be found
     *
     * @return CompletableFuture that gives the ServerInfo of the proxy when it is created
     */
    public CompletableFuture<ServerInfo> createServer(ServerCreationSettings settings) {
        ServerManager manager = findFirstAvailable(settings.getServerType());
        logger.debug("Found servermanager: " + manager);
        if (manager == null) {
            CompletableFuture<ServerInfo> future = new CompletableFuture<>();
            queuedServers.add(new AwaitingServer(settings, future));
            return future;
        }
        return manager.createServer(settings);
    }

    private int addServerManager(ServerManager serverManager) {
        int i = serverManagers.addElement(serverManager);
        serverManager.id = i;
        return i;
    }

    private void removeServerManager(ServerManager serverManager) {
        if (serverManagers.contains(serverManager)) {
            logger.debug("Removing ServerManager " + serverManagers.indexOf(serverManager));
            serverManagers.remove(serverManager);
        }
    }

    @MasterRequestSubscription
    public void onUpdateServerManager(ServerConnection connection, RequestUpdateServerManager request) {
        logger.debug("ServerManager update requested");
        new Thread(() -> {
            logger.debug("Loading jar...");
            byte[] bytes = jarManager.getJar("servermanager");
            logger.debug("Jar loaded.");
            int hash = Arrays.hashCode(bytes);
            if (request.hash == hash) {
                connection.respond(request.reqId, new ResponseUpdateServerManager(false, null));
            } else {
                connection.respond(request.reqId, new ResponseUpdateServerManager(true, bytes));
            }
            logger.debug("Response sent.");
        }).start();
    }

    @MasterRequestSubscription
    public void onIdentifyServerManager(ServerConnection connection, RequestIdentifyServerManager request) {
        String ip = request.ip == null ?
                ((InetSocketAddress) connection.connection.getSocket().getRemoteSocketAddress()).getAddress().getHostAddress() :
                request.ip;

        logger.debug("Received ServerManager identification {type: " + request.type + ", ip: " + ip + ", capacity: " + request.capacity + "}");
        ServerManager serverManager = new ServerManager(connection, -1, request.type, request.capacity, request.serverState, ip, 0, 0);
        int id = addServerManager(serverManager);
        connection.parent = serverManager;
        connection.respond(request.reqId, new ResponseIdentifyServerManager(id, ip, true));
        logger.debug("Responded with server id: " + id);

        logger.debug("Checking for queued servers...");
        if (!queuedServers.isEmpty()) {

            Iterator<AwaitingServer> iterator = queuedServers.iterator();
            while (iterator.hasNext()) {
                AwaitingServer server = iterator.next();
                if (serverManager.canCreate(server.settings.getServerType())) {
                    if (serverManager.servers >= serverManager.capacity) break;

                    logger.debug("Posting queued server: " + server.settings);
                    serverManager.createServer(server.settings)
                            .thenAccept(info -> server.future.complete(info));
                    iterator.remove();
                }
            }
        }
        logger.debug("ServerManager added.");
    }

    @MasterRequestSubscription
    public void onVerifyExecutable(ServerManager server, RequestVerifyJar request) {
        new Thread(() -> {
            byte[] bytes = jarManager.getJar(request.path);
            if (bytes == null) {
                server.connection.respond(request.reqId, new ResponseVerifyJar(false)); // A non-existant jar is never valid
                return;
            }
            int hashCode = Arrays.hashCode(bytes);
            server.connection.respond(request.reqId, new ResponseVerifyJar(hashCode == request.hashCode));
        }).start();
    }

    @MasterRequestSubscription
    public void onGetExecutable(ServerManager server, RequestGetJar request) {
        logger.debug("Executable requested: " + request.path);
        new Thread(() -> {
            logger.debug("Loading jar...");
            byte[] bytes = jarManager.getJar(request.path);
            logger.debug("Jar loaded.");
            server.connection.respond(request.reqId, new ResponseGetJar(bytes));
            logger.debug("Response sent.");
        }).start();
    }

    @MasterEventHandler
    public void onServerManagerDisconnect(ServerManagerDisconnectEvent event) {
        removeServerManager(event.server);

        checkEmpty();
    }

    public void checkEmpty() {
        if (serverManagers.isEmpty()) {
            MasterControl.getInstance().noManagers();
        }
    }
}
