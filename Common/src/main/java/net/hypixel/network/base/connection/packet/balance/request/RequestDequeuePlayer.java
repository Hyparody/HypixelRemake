package net.hypixel.network.base.connection.packet.balance.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.ultragrav.serializer.JsonMeta;

import java.util.UUID;

public class RequestDequeuePlayer extends ConnRequest {

    public UUID player;

    public RequestDequeuePlayer(UUID player) {
        this.player = player;
    }

    public RequestDequeuePlayer(JsonMeta meta) {
        this.player = meta.get("player");
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = new JsonMeta();
        meta.set("player", player);
        return meta;
    }
}
