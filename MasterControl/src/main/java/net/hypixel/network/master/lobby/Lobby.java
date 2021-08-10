package net.hypixel.network.master.lobby;

import net.hypixel.network.base.ServerInfo;
import net.hypixel.network.base.ServerState;
import net.hypixel.network.base.game.GameType;
import net.hypixel.network.master.balance.instance.CapacityManager;
import net.hypixel.network.master.connection.Server;
import net.hypixel.network.master.connection.ServerConnection;

public class Lobby implements Server {

    public final GameType type;
    public final ServerConnection serverConnection;
    public volatile ServerState serverState;
    public volatile ServerInfo serverInfo;
    public final CapacityManager capacityManager = new CapacityManager();

    public Lobby(ServerInfo serverInfo, GameType type, ServerConnection serverConnection, ServerState serverState) {
        this.type = type;
        this.serverConnection = serverConnection;
        this.serverState = serverState;
        this.serverInfo = serverInfo;
    }

    @Override
    public ServerConnection getConnection() {
        return serverConnection;
    }

    @Override
    public ServerInfo getServerInfo() {
        return serverInfo;
    }
}
