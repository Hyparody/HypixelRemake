package net.hypixel.network.base.connection.packet.database.request;

import lombok.AllArgsConstructor;
import net.hypixel.network.base.connection.ConnRequest;
import net.ultragrav.serializer.JsonMeta;

import java.util.UUID;

@AllArgsConstructor
public class RequestPlayerData extends ConnRequest {
    public UUID player;
    public boolean track = false;

    public RequestPlayerData(UUID player) {
        this.player = player;
    }

    public RequestPlayerData(JsonMeta meta) {
        this.player = meta.get("player");
        this.track = meta.getOrSet("track", true);
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = new JsonMeta();
        meta.set("player", player);
        meta.set("track", track);
        return meta;
    }
}
