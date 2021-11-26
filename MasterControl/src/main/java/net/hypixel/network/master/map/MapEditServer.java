package net.hypixel.network.master.map;

import net.hypixel.network.base.map.HypixelMap;
import net.hypixel.network.base.server.ServerInfo;
import net.hypixel.network.base.server.ServerState;
import net.hypixel.network.master.connection.Server;
import net.hypixel.network.master.connection.ServerConnection;

public class MapEditServer extends Server {
    public HypixelMap map;

    public MapEditServer(ServerConnection connection, ServerInfo serverInfo, ServerState serverState, HypixelMap map) {
        super(connection, serverInfo, serverState);

        this.map = map;
    }
}
