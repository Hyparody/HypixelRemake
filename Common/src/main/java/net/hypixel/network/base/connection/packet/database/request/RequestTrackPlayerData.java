package net.hypixel.network.base.connection.packet.database.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.ultragrav.serializer.JsonMeta;

import java.util.UUID;

public class RequestTrackPlayerData extends ConnRequest {
    public UUID player;

    public RequestTrackPlayerData(UUID player) {
        this.player = player;
    }

    public RequestTrackPlayerData(JsonMeta meta) {
        this.player = meta.get("player");
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = new JsonMeta();
        meta.set("player", player);
        return meta;
    }
}
