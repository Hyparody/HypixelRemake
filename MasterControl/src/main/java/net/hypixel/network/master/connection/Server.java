package net.hypixel.network.master.connection;

import net.hypixel.network.base.connection.packet.basic.request.RequestServerShutdown;
import net.hypixel.network.base.server.ServerInfo;
import net.hypixel.network.base.server.ServerState;

public abstract class Server {
    public final ServerConnection connection;
    public final ServerInfo serverInfo;
    public volatile ServerState serverState;

    public Server(ServerConnection connection, ServerInfo serverInfo, ServerState serverState) {
        this.connection = connection;
        this.serverInfo = serverInfo;
        this.serverState = serverState;
    }

    public ServerConnection getConnection() {
        return connection;
    }
    public ServerInfo getServerInfo() {
        return serverInfo;
    }
    public ServerState getServerState() {
        return serverState;
    }
    public void setServerState(ServerState serverState) {
        this.serverState = serverState;
    }

    public int hashCode() {
        return serverInfo.hashCode();
    }

    public void shutdown(String reason) {
        connection.request(new RequestServerShutdown(reason));
        connection.disconnect(reason);
    }
}
