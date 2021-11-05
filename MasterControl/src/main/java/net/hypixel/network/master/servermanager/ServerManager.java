package net.hypixel.network.master.servermanager;

import lombok.AllArgsConstructor;
import net.hypixel.network.base.connection.packet.servermanager.request.RequestCreateServer;
import net.hypixel.network.base.connection.packet.servermanager.request.RequestListServers;
import net.hypixel.network.base.connection.packet.servermanager.response.ResponseCreateServer;
import net.hypixel.network.base.connection.packet.servermanager.response.ResponseListServers;
import net.hypixel.network.base.server.*;
import net.hypixel.network.master.MasterControl;
import net.hypixel.network.master.connection.ServerConnection;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@AllArgsConstructor
public class ServerManager {
    public final ServerConnection connection;

    public ServerType type;
    public int capacity;
    public ServerState serverState;

    private String ip;

    public int servers = 0;

    public CompletableFuture<ServerInfo> createServer(ServerCreationSettings settings) {
        if (settings.getServerType() != type) throw new IllegalArgumentException("Illegal ServerType");

        CompletableFuture<ServerInfo> future = new CompletableFuture<>();

        servers++; // Increment servers to avoid overfilling a ServerManager when many requests happen before responses
        // This doesn't need to be accurate since the actual count is updated when responses are received
        connection.request(new RequestCreateServer(settings), res -> {
            ResponseCreateServer responseCreateServer = (ResponseCreateServer) res;
            this.servers = responseCreateServer.serverCount;
            if (responseCreateServer.success)
                future.complete(responseCreateServer.info);
            else
                MasterControl.getInstance().serverManager.createServer(settings).thenAccept(future::complete); // Try again
        });

        return future;
    }

    //Obviously do not wait for this on the main thread.
    public CompletableFuture<List<BasicServerReport>> getServers() {
        CompletableFuture<List<BasicServerReport>> future = new CompletableFuture<>();
        connection.request(new RequestListServers(), res -> {
            ResponseListServers responseListServers = (ResponseListServers) res;
            List<BasicServerReport> reports = responseListServers.getReportList();
            future.complete(reports);
        });
        return future;
    }

    @Override
    public String toString() {
        return "ServerManager{" +
                "type=" + type +
                ", capacity=" + capacity +
                ", serverState=" + serverState +
                ", ip='" + ip + '\'' +
                ", servers=" + servers +
                '}';
    }
}
