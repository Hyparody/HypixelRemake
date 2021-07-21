package net.hypixel.network.base.connection.packet.proxy.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.ultragrav.serializer.Meta;

import java.util.UUID;

public class RequestMovePlayerServer extends ConnRequest {
    public UUID player;
    public String server;

    public RequestMovePlayerServer(UUID player, String server) {
        this.player = player;
        this.server = server;
    }

    public RequestMovePlayerServer(Meta meta) {
        this.player = meta.get("player");
        this.server = meta.get("server");
    }

    @Override
    public Meta serialize() {
        Meta meta = new Meta();
        meta.set("player", player);
        meta.set("server", server);
        return meta;
    }
}
