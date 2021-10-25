package net.hypixel.network.base.connection.packet.proxy.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.base.server.ServerInfo;
import net.ultragrav.serializer.Meta;

import java.util.UUID;

public class RequestAfkPlayer extends ConnRequest {
    public UUID player;

    public RequestAfkPlayer(UUID player) {
        this.player = player;
    }

    public RequestAfkPlayer(Meta meta) {
        this.player = meta.get("player");
    }

    @Override
    public Meta serialize() {
        Meta meta = new Meta();
        meta.set("player", player);
        return meta;
    }
}
