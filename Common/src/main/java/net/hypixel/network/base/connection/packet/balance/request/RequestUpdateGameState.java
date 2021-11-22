package net.hypixel.network.base.connection.packet.balance.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.base.game.GameState;
import net.ultragrav.serializer.JsonMeta;

public class RequestUpdateGameState extends ConnRequest {

    private GameState gameState;

    public RequestUpdateGameState(GameState gameState) {
        this.gameState = gameState;
    }

    public RequestUpdateGameState(JsonMeta meta) {
        this.gameState = meta.get("state");
    }

    public GameState getGameState() {
        return gameState;
    }

    public void setGameState(GameState gameState) {
        this.gameState = gameState;
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = new JsonMeta();
        meta.set("state", gameState);
        return meta;
    }
}
