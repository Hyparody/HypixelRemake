package net.hypixel.network.master.connection;

import net.hypixel.network.util.SecuredTCPConnection;

public class ServerConnection {
    public long lastKeepAlive = System.currentTimeMillis();
    public SecuredTCPConnection connection;

    public ServerConnection(SecuredTCPConnection connection) {
        this.connection = connection;
    }

    public void sendKeepAlive() {

    }
}
