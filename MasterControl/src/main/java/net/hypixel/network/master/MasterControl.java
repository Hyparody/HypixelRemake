package net.hypixel.network.master;

import net.hypixel.network.base.connection.HyConnection;
import net.hypixel.network.master.balance.MasterBalanceManager;

import java.util.HashSet;
import java.util.Set;

public class MasterControl {

    private static MasterControl instance;

    public static MasterControl getInstance() {
        return instance;
    }

    public MasterBalanceManager balanceManager = new MasterBalanceManager();

    private Set<HyConnection> connections = new HashSet<>();

    public void handleConnection(HyConnection connection) {
        this.connections.add(connection);
    }

    public void tick() {
        for (HyConnection connection : this.connections) {
            connection.poll();
        }
    }


}
