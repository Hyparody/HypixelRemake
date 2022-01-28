package net.hypixel.network.master.servermanager;

import lombok.AllArgsConstructor;
import net.hypixel.network.base.connection.ConnResponse;
import net.hypixel.network.packet.servermanager.request.RequestCreateServer;
import net.hypixel.network.packet.servermanager.request.RequestServerManagerListServers;
import net.hypixel.network.packet.servermanager.response.ResponseCreateServer;
import net.hypixel.network.packet.servermanager.response.ResponseServerManagerListServers;
import net.hypixel.network.base.server.*;
import net.hypixel.network.master.MasterControl;
import net.hypixel.network.master.connection.RequestMaker;
import net.hypixel.network.master.connection.ServerConnection;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@AllArgsConstructor
public class ServerManager implements RequestMaker {
    public final ServerConnection connection;

    public int id;
    public ServerType type;
    public int capacity;
    public ServerState serverState;

    private String ip;

    public int servers;
    private int awaitingResponse;

    public CompletableFuture<ServerInfo> createServer(ServerCreationSettings settings) {
        if (!canCreate(settings.getServerType())) throw new IllegalArgumentException("Illegal ServerType");

        CompletableFuture<ServerInfo> future = new CompletableFuture<>();

        servers++; // Increment servers to avoid overfilling a ServerManager when many requests happen before responses
        awaitingResponse++;
        // This doesn't need to be accurate since the actual count is updated when responses are received
        connection.request(new RequestCreateServer(settings), res -> {
            ResponseCreateServer responseCreateServer = (ResponseCreateServer) res;
            awaitingResponse--;
            this.servers = responseCreateServer.serverCount + awaitingResponse;
            if (responseCreateServer.success)
                future.complete(responseCreateServer.info);
            else
                MasterControl.getInstance().serverManager.createServer(settings).thenAccept(future::complete); // Try again
        });

        return future;
    }

    public void respond(long requestId, ConnResponse response) {
        getConnection().respond(requestId, response);
    }

    //Obviously do not wait for this on the main thread.
    public CompletableFuture<List<BasicServerReport>> getServers() {
        CompletableFuture<List<BasicServerReport>> future = new CompletableFuture<>();
        connection.request(new RequestServerManagerListServers(), res -> {
            ResponseServerManagerListServers responseServerManagerListServers = (ResponseServerManagerListServers) res;
            List<BasicServerReport> reports = responseServerManagerListServers.getReportList();
            future.complete(reports);
        });
        return future;
    }

    public boolean canCreate(ServerType type) {
        return this.type == null || this.type == type;
    }

    @Override
    public String toString() {
        return "ServerManager{" +
                "type=" + type +
                ", capacity=" + capacity +
                ", serverState=" + serverState +
                ", ip='" + ip + '\'' +
                ", servers=" + servers +
                ", awaitingResponse=" + awaitingResponse +
                '}';
    }

    @Override
    public ServerConnection getConnection() {
        return connection;
    }

    @Override
    public String getName() {
        return "servermanager-" + id;
    }
}
