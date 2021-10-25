package net.hypixel.network.master.proxymanager;

import lombok.Getter;
import net.hypixel.network.base.server.ServerInfo;
import net.hypixel.network.base.server.ServerState;
import net.hypixel.network.base.connection.packet.proxy.request.RequestMovePlayerServer;
import net.hypixel.network.base.connection.packet.proxy.response.ResponseMovePlayer;
import net.hypixel.network.master.balance.instance.CapacityManager;
import net.hypixel.network.master.balance.instance.Instance;
import net.hypixel.network.master.connection.ServerConnection;
import net.hypixel.network.master.connection.Server;
import net.hypixel.network.master.proxymanager.player.MasterPlayer;

import java.util.function.Consumer;

@Getter
public class Proxy extends Server {
    public final CapacityManager capacityManager = new CapacityManager();

    public Proxy(ServerInfo serverInfo, ServerState serverState, ServerConnection connection) {
        super(connection, serverInfo, serverState);
    }

    public String getName() {
        return serverInfo.name;
    }

    public void disconnect(String reason) {
        connection.disconnect(reason);
    }

    //PROXY METHODS

    public void send(MasterPlayer player, Instance server) {
        send(player, server, null);
    }

    public void send(MasterPlayer player, Instance server, Consumer<Boolean> response) {
        if (connection.connection.isClosed())
            throw new IllegalStateException("Connection closed!");

        if (player.proxy != this)
            throw new IllegalStateException("Wrong proxy!");

        RequestMovePlayerServer request = new RequestMovePlayerServer(player.id, server.serverInfo);
        if (response != null) {
            request.callback = (r) -> {
                if (r instanceof ResponseMovePlayer) response.accept(((ResponseMovePlayer) r).result);
            };
        }
        connection.request(request);
    }

}
