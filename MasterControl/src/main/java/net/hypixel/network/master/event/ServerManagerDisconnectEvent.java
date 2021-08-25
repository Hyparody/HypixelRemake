package net.hypixel.network.master.event;

import net.hypixel.network.master.servermanager.ServerManager;

public class ServerManagerDisconnectEvent {
    public ServerManager server;

    public ServerManagerDisconnectEvent(ServerManager server) {
        this.server = server;
    }
}
