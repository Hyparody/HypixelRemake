package net.hypixel.network.master.connection;

import net.hypixel.network.base.connection.ConnResponse;
import net.hypixel.network.packet.basic.request.RequestServerShutdown;
import net.hypixel.network.base.server.ServerInfo;
import net.hypixel.network.base.server.ServerState;
import net.hypixel.network.master.MasterControl;
import net.hypixel.network.master.proxymanager.player.MasterPlayer;

import java.util.Set;

public abstract class Server implements RequestMaker {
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

    public void respond(long requestId, ConnResponse response) {
        getConnection().respond(requestId, response);
    }

    public Set<MasterPlayer> getPlayers() {
        return MasterControl.getInstance().proxyManager.playerManager.getServerPlayers(this);
    }

    @Override
    public String getName() {
        return serverInfo.name;
    }
}
