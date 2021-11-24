package net.hypixel.network.packet.proxy.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.packet.PacketInfo;
import net.ultragrav.chat.components.Component;
import net.ultragrav.serializer.JsonMeta;

import java.util.UUID;

@PacketInfo(name = "player_message")
public class RequestSendPlayerMessage extends ConnRequest {
    private final UUID player;
    private final Component message;

    public RequestSendPlayerMessage(UUID player, Component message) {
        this.player = player;
        this.message = message;
    }

    public RequestSendPlayerMessage(JsonMeta meta) {
        this.player = meta.get("player");
        this.message = meta.get("msg");
    }

    public Component getMessage() {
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
