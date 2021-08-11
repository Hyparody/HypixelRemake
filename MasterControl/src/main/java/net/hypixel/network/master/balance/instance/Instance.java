package net.hypixel.network.master.balance.instance;

import lombok.Getter;
import lombok.Setter;
import net.hypixel.network.base.ServerInfo;
import net.hypixel.network.base.ServerState;
import net.hypixel.network.base.game.GameMode;
import net.hypixel.network.base.game.GameState;
import net.hypixel.network.master.MasterControl;
import net.hypixel.network.master.connection.ServerConnection;
import net.hypixel.network.master.connection.Server;

@Getter
public class Instance extends Server {
    private final GameMode mode;
    @Setter
    private volatile GameState gameState; //Volatile so multiple threads can change it and there won't be visibility problems, lock not needed
    private final CapacityManager capacityManager = new CapacityManager();

    public Instance(ServerInfo serverInfo, GameMode mode, ServerConnection connection, GameState gameState, ServerState serverState) {
        super(connection, serverInfo, serverState);
        this.mode = mode;
        this.gameState = gameState;
    }

    public String getName() {
        return serverInfo.name;
    }

    public void disconnect(String reason) {
        connection.disconnect(reason);
    }
}
