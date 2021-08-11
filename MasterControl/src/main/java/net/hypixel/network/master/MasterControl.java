package net.hypixel.network.master;

import net.hypixel.network.base.ServerState;
import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.base.connection.HyConnClient;
import net.hypixel.network.base.connection.packet.basic.request.RequestGetServer;
import net.hypixel.network.base.connection.packet.basic.request.RequestIdentifyProxy;
import net.hypixel.network.base.connection.packet.basic.request.RequestUpdateServerState;
import net.hypixel.network.base.connection.packet.basic.response.ResponseGetServer;
import net.hypixel.network.base.connection.packet.party.request.RequestCreateParty;
import net.hypixel.network.base.connection.packet.party.response.ResponseCreateParty;
import net.hypixel.network.base.connection.packet.proxy.request.RequestPlayerJoin;
import net.hypixel.network.master.balance.MasterBalanceManager;
import net.hypixel.network.master.balance.instance.Instance;
import net.hypixel.network.master.connection.*;
import net.hypixel.network.master.database.MasterDatabase;
import net.hypixel.network.master.event.MasterEvents;
import net.hypixel.network.master.key.KeyManager;
import net.hypixel.network.master.lobby.Lobby;
import net.hypixel.network.master.lobby.MasterLobbyManager;
import net.hypixel.network.master.party.MasterPartyManager;
import net.hypixel.network.master.proxymanager.MasterProxyManager;
import net.hypixel.network.master.proxymanager.Proxy;
import net.hypixel.network.master.proxymanager.player.MasterPlayer;

import java.util.*;
import java.util.concurrent.locks.ReentrantLock;

public class MasterControl {

    //40 ticks a second (25ms delay)

    private static volatile MasterControl instance;

    private final Timer loop = new Timer("MasterControl Loop");

    public static MasterControl getInstance() {
        return instance;
    }

    public final ReentrantLock lock = new ReentrantLock();
    private final List<ServerConnection> connections = new ArrayList<>();

    //Modules
    public MasterBalanceManager balanceManager;
    public MasterProxyManager proxyManager;
    public MasterDatabase database;
    public MasterPartyManager partyManager;
    public MasterLobbyManager lobbyManager;
    public KeyManager keyManager;

    public MasterConnectionListener connectionListener = new MasterConnectionListener(1144);

    public MasterControl() throws Exception {
        instance = this;
        new RequestSubscriptions();
        new MasterEvents();
        balanceManager = new MasterBalanceManager();
        proxyManager = new MasterProxyManager();
        database = new MasterDatabase();
        partyManager = new MasterPartyManager();
        lobbyManager = new MasterLobbyManager();
        keyManager = new KeyManager();

        RequestSubscriptions.getInstance().subscribe(this);
        MasterEvents.getInstance().subscribe(this, MasterControl.class);

        connectionListener.start();

        loop();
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

            if (System.currentTimeMillis() - connection.lastKeepAlive > 15000) {
                //Disconnect after 15 seconds
                connection.disconnect("Keep Alive Timeout");
            }

            if (tick % (40 * 5) == 0) { //Send keep-alive every 5 seconds
                connection.sendKeepAlive();
                System.out.println("Sent keep alive.");
            }
        }

        balanceManager.getMatchMaker().update();

        tick++;
    }

    //Test
    public static void main(String[] args) throws Exception {
        new Thread(() -> {
            try {
                new MasterControl();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }, "MasterControl").start();

        Thread.sleep(100);

        HyConnClient client = new HyConnClient("") {
            @Override
            public void onRequest(ConnRequest request) {
                System.out.println("Received: " + request.getClass().getSimpleName());
            }
        };
        client.connect("localhost", 1144);
        client.poll();
        client.request(new RequestIdentifyProxy(null, ServerState.ONLINE));
        UUID id = UUID.randomUUID();
        UUID id2 = UUID.randomUUID();

        client.request(new RequestPlayerJoin(id, "Grav"));
        client.request(new RequestPlayerJoin(id2, "Grav2"));
        client.request(new RequestCreateParty(id, id2).setCallback((r) -> System.out.println(((ResponseCreateParty)r).result.toString())));

        Timer clientTimer = new Timer("Client Connection");

        TimerTask task = new TimerTask() {
            @Override
            public void run() {
                client.poll();
            }
        };
        clientTimer.schedule(task, 10, 10);
    }

    public MasterPlayer getPlayer(UUID id) {
        return proxyManager.playerManager.getPlayer(id);
    }

    @RequestSubscription
    private void onChangeServerState(Server server, RequestUpdateServerState request) {
        server.setServerState(request.state);
    }

    @RequestSubscription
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
        }
    }
}
