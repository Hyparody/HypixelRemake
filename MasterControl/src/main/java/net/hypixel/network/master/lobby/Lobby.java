package net.hypixel.network.master.lobby;

import net.hypixel.network.base.game.GameType;
import net.hypixel.network.base.map.HypixelMap;
import net.hypixel.network.base.server.ServerInfo;
import net.hypixel.network.base.server.ServerState;
import net.hypixel.network.master.connection.Server;
import net.hypixel.network.master.connection.ServerConnection;

public class Lobby extends Server {
    public final GameType type;
    public final HypixelMap map;

    public Lobby(ServerInfo serverInfo, GameType type, ServerConnection serverConnection, ServerState serverState, HypixelMap map) {
        super(serverConnection, serverInfo, serverState);
        this.type = type;
        this.serverState = serverState;
        this.map = map;
    }
}
