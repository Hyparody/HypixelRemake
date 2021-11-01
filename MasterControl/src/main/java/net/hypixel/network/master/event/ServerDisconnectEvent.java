package net.hypixel.network.master.event;

import net.hypixel.network.master.connection.Server;

public class ServerDisconnectEvent extends MasterEvent {
    public Server server;

    public ServerDisconnectEvent(Server server) {
        this.server = server;
    }
}
