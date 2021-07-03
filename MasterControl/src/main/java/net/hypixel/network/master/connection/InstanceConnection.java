package net.hypixel.network.master.connection;

import net.hypixel.network.base.connection.HyConnection;
import net.hypixel.network.util.SecuredTCPConnection;

public class InstanceConnection extends HyConnection {
    public long lastKeepAlive = System.currentTimeMillis();

    public InstanceConnection(SecuredTCPConnection connection) {
        this.connection = connection;
    }

    public void sendKeepAlive() {
    }
}
