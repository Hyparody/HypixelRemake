package net.hypixel.network.master.proxymanager;

import lombok.Getter;
import lombok.Setter;
import net.hypixel.network.base.ServerState;
import net.hypixel.network.master.MasterControl;
import net.hypixel.network.master.connection.ServerConnection;

@Getter
public class Proxy {
    private String name;
    private ServerConnection connection;

    @Setter
    private ServerState serverState;

    public Proxy(String name, ServerState serverState, ServerConnection connection) {
        this.name = name;
        this.connection = connection;
        this.serverState = serverState;

        connection.onDisconnect.put("DISC_CALLBACK_PROXY", () -> MasterControl.getInstance().proxyManager.removeProxy(name));
    }

    public void disconnect(String reason) {
        connection.disconnect(reason);
    }
}
