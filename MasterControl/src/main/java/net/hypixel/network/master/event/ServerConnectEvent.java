package net.hypixel.network.master.event;

import net.hypixel.network.master.connection.ServerConnection;

public class ServerConnectEvent {
    private final ServerConnection connection;

    public ServerConnectEvent(ServerConnection connection) {
        this.connection = connection;
    }

    public ServerConnection getConnection() {
        return connection;
    }
}
