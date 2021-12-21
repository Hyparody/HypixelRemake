package net.hypixel.network.packet.instance.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.base.game.GameMode;
import net.hypixel.network.base.game.GameState;
import net.hypixel.network.base.server.ServerInfo;
import net.hypixel.network.base.server.ServerState;
import net.hypixel.network.packet.PacketInfo;
import net.ultragrav.serializer.JsonMeta;

@PacketInfo(name = "update_game_state")
public class RequestUpdateGameState extends ConnRequest {
    public GameState gameState;

    public RequestUpdateGameState(GameState gameState) {
        this.gameState = gameState;
    }

    public RequestUpdateGameState(JsonMeta meta) {
        this.gameState = meta.get("game_state");
    }

    @Override
    public JsonMeta serialize() {
        return new JsonMeta()
                .set("game_state", gameState);
    }
}
