package net.hypixel.network.master.lobby;

import net.hypixel.network.base.ServerInfo;
import net.hypixel.network.base.ServerState;
import net.hypixel.network.base.game.GameType;
import net.hypixel.network.master.MasterControl;
import net.hypixel.network.master.balance.instance.CapacityManager;
import net.hypixel.network.master.connection.Server;
import net.hypixel.network.master.connection.ServerConnection;

public class Lobby extends Server {

    public final GameType type;
    public final CapacityManager capacityManager = new CapacityManager();

    public Lobby(ServerInfo serverInfo, GameType type, ServerConnection serverConnection, ServerState serverState) {
        super(serverConnection, serverInfo, serverState);
        this.type = type;
        this.serverState = serverState;
    }
}
