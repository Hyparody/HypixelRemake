package net.hypixel.network.master.balance.instance;

import lombok.Getter;
import lombok.Setter;
import net.hypixel.network.base.game.GameState;
import net.hypixel.network.master.connection.InstanceConnection;

@Getter
public class Instance {
    private String name;
    private String mode; //TODO change to enum
    private InstanceConnection connection;
    @Setter
    private volatile GameState gameState; //Volatile so multiple threads can change it and there won't be visibility problems, lock not needed
    @Setter
    private volatile InstanceState instanceState;
    private CapacityManager capacityManager;
}
