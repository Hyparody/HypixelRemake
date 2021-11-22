package net.hypixel.network.base.connection.packet.balance.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.ultragrav.serializer.JsonMeta;

import java.util.UUID;

public class RequestUpdatePlayerServer extends ConnRequest {

    private UUID playerId;

    public RequestUpdatePlayerServer(UUID playerId) {
        this.playerId = playerId;
    }

    public UUID getPlayerId() {
        return playerId;
    }

    public RequestUpdatePlayerServer(JsonMeta meta) {
        this.playerId = meta.get("playerId");
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = new JsonMeta();
        meta.set("playerId", playerId);
        return meta;
    }
}
