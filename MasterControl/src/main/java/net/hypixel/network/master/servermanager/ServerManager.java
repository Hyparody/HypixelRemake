package net.hypixel.network.master.servermanager;

import lombok.AllArgsConstructor;
import net.hypixel.network.base.server.ServerState;
import net.hypixel.network.base.server.ServerType;
import net.hypixel.network.master.connection.ServerConnection;

@AllArgsConstructor
public class ServerManager {
    public final ServerConnection connection;

    public ServerType type;
    public int capacity;
    public ServerState serverState;

    private String ip;

    public int servers = 0;
}
