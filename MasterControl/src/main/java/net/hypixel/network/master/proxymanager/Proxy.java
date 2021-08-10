package net.hypixel.network.master.proxymanager;

import lombok.Getter;
import lombok.Setter;
import net.hypixel.network.base.ServerInfo;
import net.hypixel.network.base.ServerState;
import net.hypixel.network.base.connection.packet.proxy.request.RequestMovePlayerServer;
import net.hypixel.network.base.connection.packet.proxy.response.ResponseMovePlayer;
import net.hypixel.network.master.MasterControl;
import net.hypixel.network.master.balance.instance.CapacityManager;
import net.hypixel.network.master.balance.instance.Instance;
import net.hypixel.network.master.connection.ServerConnection;
import net.hypixel.network.master.connection.Server;
import net.hypixel.network.master.proxymanager.player.MasterPlayer;

import java.util.function.Consumer;

@Getter
public class Proxy implements Server {
    private ServerInfo serverInfo;
    private ServerConnection connection;
    public final CapacityManager capacityManager = new CapacityManager();

    @Setter
    private volatile ServerState serverState;

    public Proxy(ServerInfo serverInfo, ServerState serverState, ServerConnection connection) {
        this.serverInfo = serverInfo;
        this.connection = connection;
        this.serverState = serverState;

        connection.onDisconnect.put("DISC_CALLBACK_PROXY", () -> MasterControl.getInstance().proxyManager.removeProxy(serverInfo.name));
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

        RequestMovePlayerServer request = new RequestMovePlayerServer(player.id, server.getName());
        if (response != null) {
            request.callback = (r) -> {
                if (r instanceof ResponseMovePlayer) response.accept(((ResponseMovePlayer) r).result);
            };
        }
        connection.request(request);
    }

}
