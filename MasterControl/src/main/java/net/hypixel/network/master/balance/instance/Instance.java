package net.hypixel.network.master.balance.instance;

import lombok.Getter;
import lombok.Setter;
import net.hypixel.network.base.ServerState;
import net.hypixel.network.base.game.GameState;
import net.hypixel.network.master.MasterControl;
import net.hypixel.network.master.connection.ServerConnection;
import net.hypixel.network.master.connection.ServerConnectionHolder;

@Getter
public class Instance implements ServerConnectionHolder {
    private final String name;
    private final String mode; //TODO change to enum
    private final ServerConnection connection;
    @Setter
    private volatile GameState gameState; //Volatile so multiple threads can change it and there won't be visibility problems, lock not needed
    @Setter
    private volatile ServerState instanceState;
    private final CapacityManager capacityManager = new CapacityManager();

    public Instance(String name, String mode, ServerConnection connection, GameState gameState, ServerState instanceState) {
        this.name = name;
        this.mode = mode;
        this.connection = connection;
        this.gameState = gameState;
        this.instanceState = instanceState;

        connection.onDisconnect.put("DISC_CALLBACK_INSTANCE", () -> MasterControl.getInstance().balanceManager.removeInstance(name));
    }

    public void disconnect(String reason) {
        connection.disconnect(reason);
    }
}
