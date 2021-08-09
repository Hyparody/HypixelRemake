package net.hypixel.network.master.balance.instance;

import lombok.Getter;
import lombok.Setter;
import net.hypixel.network.base.ServerInfo;
import net.hypixel.network.base.ServerState;
import net.hypixel.network.base.game.GameState;
import net.hypixel.network.base.game.GameType;
import net.hypixel.network.master.MasterControl;
import net.hypixel.network.master.connection.ServerConnection;
import net.hypixel.network.master.connection.Server;

@Getter
public class Instance implements Server {
    public final String name;
    public final GameType mode; //TODO change to enum
    public final ServerConnection connection;
    public ServerInfo serverInfo;
    @Setter
    public volatile GameState gameState; //Volatile so multiple threads can change it and there won't be visibility problems, lock not needed
    @Setter
    public volatile ServerState serverState;
    public final CapacityManager capacityManager = new CapacityManager();

    public Instance(ServerInfo serverInfo, GameType mode, ServerConnection connection, GameState gameState, ServerState serverState) {
        this.name = serverInfo.name;
        this.serverInfo = serverInfo;
        this.mode = mode;
        this.connection = connection;
        this.gameState = gameState;
        this.serverState = serverState;

        connection.onDisconnect.put("DISC_CALLBACK_INSTANCE", () -> MasterControl.getInstance().balanceManager.removeInstance(name));
    }

    public void disconnect(String reason) {
        connection.disconnect(reason);
    }
}
