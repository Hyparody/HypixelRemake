package net.hypixel.network.base.connection.packet.basic;

import net.hypixel.network.base.ServerState;
import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.base.game.GameState;
import net.ultragrav.serializer.Meta;

public class RequestIdentifyInstance extends ConnRequest {

    public String name;
    public String mode;
    public GameState gameState;
    public ServerState serverState;

    public RequestIdentifyInstance(String name, String mode, GameState gameState, ServerState serverState) {
        this.name = name;
        this.mode = mode;
        this.gameState = gameState;
        this.serverState = serverState;
    }

    public RequestIdentifyInstance(Meta meta) {
        this.name = meta.get("name");
        this.mode = meta.get("mode");
        this.gameState = meta.get("game_state");
        this.serverState = meta.get("server_state");
    }

    @Override
    public Meta serialize() {
        Meta meta = new Meta();
        meta.set("name", name);
        meta.set("mode", mode);
        meta.set("game_state", gameState);
        meta.set("server_state", serverState);
        return meta;
    }
}
