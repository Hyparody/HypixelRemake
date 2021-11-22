package net.hypixel.network.base.connection.packet.balance.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.base.game.GameType;
import net.ultragrav.serializer.JsonMeta;

public class RequestLobbyAssignment extends ConnRequest {

    public GameType gameType;

    public RequestLobbyAssignment(GameType type) {
        this.gameType = type;
    }

    public RequestLobbyAssignment(JsonMeta meta) {
        this.gameType = meta.get("game_type");
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = new JsonMeta();
        meta.set("game_type", gameType);
        return meta;
    }
}
