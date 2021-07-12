package net.hypixel.network.master;

import net.hypixel.network.base.connection.HyConnection;
import net.hypixel.network.master.balance.MasterBalanceManager;
import net.hypixel.network.master.connection.ServerConnection;
import net.hypixel.network.master.proxymanager.MasterProxyManager;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;

public class MasterControl {

    private static MasterControl instance;

    public static MasterControl getInstance() {
        return instance;
    }

    public final ReentrantLock lock = new ReentrantLock();
    private final List<ServerConnection> connections = new ArrayList<>();

    //Modules
    public MasterBalanceManager balanceManager = new MasterBalanceManager();
    public MasterProxyManager proxyManager = new MasterProxyManager();

    public void handleConnection(ServerConnection connection) {
        connections.add(connection);
    }

    public List<HyConnection> getConnections() {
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

    public void tick() {
        for (ServerConnection connection : this.connections) {
            connection.poll();
        }
    }
}
