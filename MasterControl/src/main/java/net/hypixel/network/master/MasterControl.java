package net.hypixel.network.master;

import net.hypixel.constants.ExitCodes;
import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.base.game.GameTypes;
import net.hypixel.network.base.server.ServerCreationSettings;
import net.hypixel.network.base.server.ServerType;
import net.hypixel.network.master.balance.MasterBalanceManager;
import net.hypixel.network.master.balance.instance.Instance;
import net.hypixel.network.master.command.MasterCommandManager;
import net.hypixel.network.master.connection.*;
import net.hypixel.network.master.console.MasterConsole;
import net.hypixel.network.master.console.MasterConsoleSender;
import net.hypixel.network.master.database.MasterDatabase;
import net.hypixel.network.master.event.MasterEvents;
import net.hypixel.network.master.event.ServerConnectEvent;
import net.hypixel.network.master.goliath.MasterGoliathManager;
import net.hypixel.network.master.key.KeyManager;
import net.hypixel.network.master.lobby.Lobby;
import net.hypixel.network.master.lobby.MasterLobbyManager;
import net.hypixel.network.master.map.MapEditServer;
import net.hypixel.network.master.map.MasterMapManager;
import net.hypixel.network.master.party.MasterPartyManager;
import net.hypixel.network.master.proxymanager.MasterProxyManager;
import net.hypixel.network.master.proxymanager.Proxy;
import net.hypixel.network.master.proxymanager.player.MasterPlayer;
import net.hypixel.network.master.scheduler.MasterScheduler;
import net.hypixel.network.master.servermanager.MasterServerManager;
import net.hypixel.network.master.servermanager.ServerManager;
import net.hypixel.network.packet.basic.request.RequestFullShutdown;
import net.hypixel.network.packet.basic.request.RequestGetServer;
import net.hypixel.network.packet.basic.request.RequestServerShutdown;
import net.hypixel.network.packet.basic.request.RequestUpdateServerState;
import net.hypixel.network.packet.basic.response.ResponseGetServer;
import net.hypixel.network.packet.master.request.RequestRedirect;
import net.hypixel.util.FileUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.locks.ReentrantLock;

public class MasterControl {
    public Logger logger = LoggerFactory.getLogger("MasterControl");
    //40 ticks a second (25ms delay)

    public File sourceFile;

    private static volatile MasterControl instance;

    private final Timer loop = new Timer("MasterControl Main Thread");
    public final MasterConsoleSender consoleSender = new MasterConsoleSender();

    public static MasterControl getInstance() {
        return instance;
    }

    public final ReentrantLock lock = new ReentrantLock();
    private final List<ServerConnection> connections = new ArrayList<>();

    //Modules
    public MasterScheduler scheduler;
    public MasterBalanceManager balanceManager;
    public MasterProxyManager proxyManager;
    public MasterDatabase database;
    public MasterPartyManager partyManager;
    public MasterLobbyManager lobbyManager;
    public MasterServerManager serverManager;
    public KeyManager keyManager;
    public MasterMapManager mapManager;
    public MasterConsole console;
    public MasterCommandManager commandManager;
    public MasterGoliathManager goliathManager;

    //Connection listener listens for connections for proxies, servers, lobbies, etc.
    public MasterConnectionListener connectionListener = new MasterConnectionListener(1144);

    public MasterControl() throws Exception {
        if (checkUpdates()) {
            System.exit(ExitCodes.UPDATED);
            return;
        }
        logger.info("Starting MasterControl...");
        instance = this;

        logger.debug("Starting up events...");
        //These two classes are for handling events, one is for requests from servers
        //and the other is for master-control specific events.
        new MasterRequestSubscriptions();
        new MasterEvents();

        try {
            // Instantiate modules
            logger.debug("Initializing modules...");
            scheduler = new MasterScheduler();
            commandManager = new MasterCommandManager();
            balanceManager = new MasterBalanceManager();
            proxyManager = new MasterProxyManager();
            database = new MasterDatabase();
            partyManager = new MasterPartyManager();
            lobbyManager = new MasterLobbyManager();
            serverManager = new MasterServerManager();
            keyManager = new KeyManager();
            mapManager = new MasterMapManager(new File("maps"));
            console = new MasterConsole();
            goliathManager = new MasterGoliathManager();
        } catch(Exception e) {
            e.printStackTrace();
            return;
        }

        logger.debug("Modules initialized");

        // Test servers
        logger.debug("Creating default servers...");
        serverManager.createServer(ServerCreationSettings.builder(keyManager.generate("proxytest", 1).key).build());
        serverManager.createServer(ServerCreationSettings.builder(keyManager.generate("lobbytest", 1).key)
                .gameType(null)
                .map("mainlobby")
                .build()); // Main lobby
        serverManager.createServer(ServerCreationSettings.builder(keyManager.generate("lobbytest2", 1).key)
                .gameType(null)
                .map("mainlobby")
                .build()); // Main lobby
        serverManager.createServer(ServerCreationSettings.builder(keyManager.generate("lobbytest3", 1).key)
                .gameType(null)
                .map("mainlobby")
                .build()); // Main lobby
        serverManager.createServer(ServerCreationSettings.builder(keyManager.generate("bwlobbytest1", 1).key)
                .gameType(GameTypes.BEDWARS)
                .serverType(ServerType.LOBBY)
                .map("bedwarslobby")
                .build()); // Bedwars lobby
        serverManager.createServer(ServerCreationSettings.builder(keyManager.generate("minitest", 1).key)
                .gameType(GameTypes.BEDWARS)
                .gameMode(GameTypes.BEDWARS.modeRegistry.get("bedwars_four_four"))
                .map("ashore")
                .build());
        logger.debug("Server creations queued!");

        //Sign up for events
        MasterRequestSubscriptions.getInstance().subscribe(this);
        MasterEvents.getInstance().subscribe(this, MasterControl.class);

        logger.debug("Start listening for connections...");
        //Start listening for connections
        connectionListener.start();
        logger.debug("Listening on port 1144!");

        loop();
    }

    private boolean scheduledShutdown = false;
    public void shutdown() {
        logger.info("Shutting down...");

        connectionListener.acceptingConnections = false;

        scheduledShutdown = true;

        RequestServerShutdown req = new RequestServerShutdown("Full shutdown");
        for (ServerManager serverManager : this.serverManager.getServerManagers()) {
            serverManager.connection.request(req);
        }

        serverManager.checkEmpty();
    }

    /**
     * Called from MasterServerManager when no more server managers are running
     */
    public void noManagers() {
        if (scheduledShutdown)
            disable();
    }

    private void disable() {
        logger.info("Disabling MasterControl...");

        loop.cancel();
        keyManager.saveKeys();

        // Disconnect all connections.
        for (ServerConnection connection : new ArrayList<>(connections)) {
            connection.disconnect("Master Shutdown");
        }

        // Close the connection listener
        try {
            connectionListener.close();
        } catch(Exception e) {
            logger.error("Exception while closing the connection listener", e);
        }

        serverManager.jarManager.end();

        database.end();

        console.end();
    }

    private void loop() {
        int delay = 1000 / 40;

        TimerTask task = new TimerTask() {
            @Override
            public void run() {
                tick();
            }
        };

        loop.schedule(task, 0, delay);
    }

    public void handleConnection(ServerConnection connection) {
        connections.add(connection);
        ServerConnectEvent event = new ServerConnectEvent(connection);
        MasterEvents.getInstance().publish(event);
    }

    public List<ServerConnection> getConnections() {
        lock.lock();
        try {
            return new ArrayList<>(connections);
        } finally {
            lock.unlock();
        }
    }

    public void onDisconnect(ServerConnection connection) {
        lock.lock();
        connections.remove(connection);
        lock.unlock();
    }

    public long tick = 0;

    public void tick() {
        connectionListener.tick();

        for (ServerConnection connection : getConnections()) {
            connection.poll();

            //Disconnect after 15 seconds
            if (System.currentTimeMillis() - connection.lastKeepAlive > 15000) {
                logger.debug("Removed server because of Keep Alive Timeout: " + connection.parent);
                connection.disconnect("Keep Alive Timeout");
            }

            //Send keep-alive every 5 seconds
            if (tick % (40 * 5) == 0) {
                connection.sendKeepAlive();
            }
        }

        balanceManager.getMatchMaker().update();

        scheduler.tick();

        tick++;
    }

    //Test
    public static void main(String[] args) throws Exception {
        new MasterControl();
    }

    public MasterPlayer getPlayer(UUID id) {
        return proxyManager.playerManager.getPlayer(id);
    }

    private RequestMaker getRequestMaker(String name) {
        Lobby lobby = lobbyManager.getLobby(name);
        if (lobby != null)
            return lobby;

        Instance instance = balanceManager.getInstance(name);
        if (instance != null)
            return instance;

        Proxy proxy = proxyManager.getProxy(name);
        if (proxy != null)
            return proxy;

        MapEditServer mapEditServer = mapManager.getMapEdit(name);
        if (mapEditServer != null)
            return mapEditServer;

        return null;
    }

    //
    // Events
    //

    @MasterRequestSubscription
    private void onChangeServerState(Server server, RequestUpdateServerState request) {
        server.setServerState(request.state);
    }

    @MasterRequestSubscription
    private void onGetServer(Server server, RequestGetServer request) {
        Lobby lobby = lobbyManager.getLobby(request.name);
        if (lobby != null) {
            server.connection.respond(request.reqId, new ResponseGetServer(lobby.serverInfo));
            return;
        }
        Instance instance = balanceManager.getInstance(request.name);
        if (instance != null) {
            server.connection.respond(request.reqId, new ResponseGetServer(instance.serverInfo));
            return;
        }
        Proxy proxy = proxyManager.getProxy(request.name);
        if (proxy != null) {
            server.connection.respond(request.reqId, new ResponseGetServer(proxy.serverInfo));
            return;
        }
        MapEditServer mapEditServer = mapManager.getMapEdit(request.name);
        if (mapEditServer != null) {
            server.connection.respond(request.reqId, new ResponseGetServer(mapEditServer.serverInfo));
            return;
        }
    }

    @MasterRequestSubscription
    public void onFullShutdown(Server server, RequestFullShutdown request) {
        // TODO: Shut down everything
        disable();
    }

    @MasterRequestSubscription
    public void onRedirect(RequestMaker server, RequestRedirect req) {
        logger.info("Received redirect request from " + server.getName() + " to " + req.target);

        RequestMaker target = getRequestMaker(req.target);
        if (target == null) return; // No such server

        ConnRequest request = req.request;
        if (req.response) {
            request.callback = res -> server.respond(req.reqId, res);
        }
        target.getConnection().request(request);
    }

    private boolean checkUpdates() {
        logger.info("Checking for updates...");
        this.sourceFile = new File(System.getenv("HYPARODY_SOURCE"));

        File masterControlSource = new File(this.sourceFile, "MasterControl-1.0-SNAPSHOT.jar");
        File jar = new File(getClass().getProtectionDomain().getCodeSource().getLocation().getPath());

        if (FileUtil.compare(masterControlSource, jar)) {
            logger.info("Already up-to-date.");
            return false;
        }

        try {
            FileUtil.copyAndOverwrite(masterControlSource, jar);
        } catch (IOException e) {
            logger.error("Could not update MasterControl jar", e);
            return false;
        }

        return true; // Gracefully shut down
    }
}
