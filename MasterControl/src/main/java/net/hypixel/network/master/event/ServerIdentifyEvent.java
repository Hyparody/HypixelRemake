package net.hypixel.network.master.event;

import net.hypixel.network.base.server.ServerType;
import net.hypixel.network.master.connection.Server;

public class ServerIdentifyEvent {
    private final ServerType serverType;
    private final Server server;

    public ServerIdentifyEvent(ServerType serverType, Server server) {
        this.serverType = serverType;
        this.server = server;
    }

    public Server getServer() {
        return server;
    }

    public ServerType getServerType() {
        return serverType;
    }
}
