package net.hypixel.network.base.connection.packet.proxy.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.ultragrav.serializer.Meta;

import java.util.UUID;

public class RequestSendPlayerMessage extends ConnRequest {

    private final UUID player;
    private final String message;

    public RequestSendPlayerMessage(UUID player, String message) {
        this.player = player;
        this.message = message;
    }

    public RequestSendPlayerMessage(Meta meta) {
        this.player = meta.get("player");
        this.message = meta.get("msg");
    }

    public String getMessage() {
        return message;
    }

    @Override
    public Meta serialize() {
        Meta meta = new Meta();
        meta.set("player", player);
        meta.set("msg", message);
        return meta;
    }
}
