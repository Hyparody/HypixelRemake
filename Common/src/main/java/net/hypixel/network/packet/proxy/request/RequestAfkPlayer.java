package net.hypixel.network.packet.proxy.request;

import lombok.experimental.PackagePrivate;
import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.packet.PacketInfo;
import net.ultragrav.serializer.JsonMeta;

import java.util.UUID;

@PacketInfo(name = "afk_player")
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
