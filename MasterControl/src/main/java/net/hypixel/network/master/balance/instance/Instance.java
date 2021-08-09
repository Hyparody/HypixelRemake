package net.hypixel.network.master.balance.instance;

import lombok.Getter;
import lombok.Setter;
import net.hypixel.network.base.ServerInfo;
import net.hypixel.network.base.ServerState;
import net.hypixel.network.base.game.GameState;
import net.hypixel.network.base.game.GameType;
import net.hypixel.network.base.game.GameTypes;
import net.hypixel.network.master.MasterControl;
import net.hypixel.network.master.connection.ServerConnection;
import net.hypixel.network.master.connection.Server;

@Getter
public class Instance implements Server {
    private final ServerInfo serverInfo;
    private final GameType mode;
    private final ServerConnection connection;
    @Setter
    private volatile GameState gameState; //Volatile so multiple threads can change it and there won't be visibility problems, lock not needed
    @Setter
    private volatile ServerState instanceState;
    private final CapacityManager capacityManager = new CapacityManager();

    public Instance(ServerInfo serverInfo, GameType mode, ServerConnection connection, GameState gameState, ServerState instanceState) {
        this.serverInfo = serverInfo;
        this.mode = mode;
        this.connection = connection;
        this.gameState = gameState;
        this.instanceState = instanceState;

        connection.onDisconnect.put("DISC_CALLBACK_INSTANCE", () -> MasterControl.getInstance().balanceManager.removeInstance(serverInfo.name));
    }

    public String getName() {
        return serverInfo.name;
    }

    public void disconnect(String reason) {
        connection.disconnect(reason);
    }
}
