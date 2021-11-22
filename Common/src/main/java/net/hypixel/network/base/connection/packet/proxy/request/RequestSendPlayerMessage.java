package net.hypixel.network.base.connection.packet.proxy.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.ultragrav.serializer.JsonMeta;

import java.util.UUID;

public class RequestSendPlayerMessage extends ConnRequest {

    private final UUID player;
    private final String message;

    public RequestSendPlayerMessage(UUID player, String message) {
        this.player = player;
        this.message = message;
    }

    public RequestSendPlayerMessage(JsonMeta meta) {
        this.player = meta.get("player");
        this.message = meta.get("msg");
    }

    public String getMessage() {
        return message;
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = new JsonMeta();
        meta.set("player", player);
        meta.set("msg", message);
        return meta;
    }
}
