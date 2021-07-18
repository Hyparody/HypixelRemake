package net.hypixel.network.master;

import net.hypixel.network.master.balance.MasterBalanceManager;
import net.hypixel.network.master.connection.ServerConnection;
import net.hypixel.network.master.database.MasterDatabase;
import net.hypixel.network.master.event.MasterEvents;
import net.hypixel.network.master.party.MasterPartyManager;
import net.hypixel.network.master.proxymanager.MasterProxyManager;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;

public class MasterControl {

    //40 ticks a second (25ms delay)

    private static volatile MasterControl instance;

    public static MasterControl getInstance() {
        return instance;
    }

    public final ReentrantLock lock = new ReentrantLock();
    private final List<ServerConnection> connections = new ArrayList<>();

    //Modules
    public MasterBalanceManager balanceManager = new MasterBalanceManager();
    public MasterProxyManager proxyManager = new MasterProxyManager();
    public MasterDatabase database = new MasterDatabase();
    public MasterPartyManager partyManager = new MasterPartyManager();

    public MasterControl() {
        instance = this;
        new MasterEvents();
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
        for (ServerConnection connection : getConnections()) {
            connection.poll();

            if (System.currentTimeMillis() - connection.lastKeepAlive > 15000) {
                //Disconnect after 15 seconds
                connection.disconnect("Keep Alive Timeout");
            }

            if (tick % (40 * 5) == 0) { //Send keep-alive every 5 seconds
                connection.sendKeepAlive();
            }
        }

        tick++;
    }
}
