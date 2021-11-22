package net.hypixel.network.base.connection.packet.proxy.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.base.server.ServerInfo;
import net.ultragrav.serializer.JsonMeta;

import java.util.UUID;

public class RequestAfkPlayer extends ConnRequest {
    public UUID player;

    public RequestAfkPlayer(UUID player) {
        this.player = player;
    }

    public RequestAfkPlayer(JsonMeta meta) {
        this.player = meta.get("player");
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = new JsonMeta();
        meta.set("player", player);
        return meta;
    }
}
