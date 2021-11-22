package net.hypixel.network.base.connection.packet.database.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.ultragrav.serializer.JsonMeta;

import java.util.UUID;

public class RequestUntrackPlayerData extends ConnRequest {
    public UUID player;

    public RequestUntrackPlayerData(UUID player) {
        this.player = player;
    }

    public RequestUntrackPlayerData(JsonMeta meta) {
        this.player = meta.get("player");
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = new JsonMeta();
        meta.set("player", player);
        return meta;
    }
}
