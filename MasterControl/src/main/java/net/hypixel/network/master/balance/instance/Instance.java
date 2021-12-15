package net.hypixel.network.master.balance.instance;

import lombok.Getter;
import lombok.Setter;
import net.hypixel.network.base.map.HypixelMap;
import net.hypixel.network.base.server.ServerInfo;
import net.hypixel.network.base.server.ServerState;
import net.hypixel.network.base.game.GameMode;
import net.hypixel.network.base.game.GameState;
import net.hypixel.network.master.connection.ServerConnection;
import net.hypixel.network.master.connection.Server;

@Getter
public class Instance extends Server {
    private final GameMode mode;
    @Setter
    private volatile GameState gameState; //Volatile so multiple threads can change it and there won't be visibility problems, lock not needed
    private final MatchHelper matchHelper = new MatchHelper(() -> getPlayers().size());
    @Getter
    private HypixelMap map;

    private int gameNum = 0;

    public Instance(ServerInfo serverInfo, GameMode mode, ServerConnection connection, GameState gameState, ServerState serverState, HypixelMap map) {
        super(connection, serverInfo, serverState);
        this.mode = mode;
        this.gameState = gameState;
        this.map = map;
    }

    public void incrementGameNum() {
        gameNum++;
    }

    public int getGameNum() {
        return gameNum;
    }

    public String getName() {
        return serverInfo.name;
    }

    public void disconnect(String reason) {
        connection.disconnect(reason);
    }
}
