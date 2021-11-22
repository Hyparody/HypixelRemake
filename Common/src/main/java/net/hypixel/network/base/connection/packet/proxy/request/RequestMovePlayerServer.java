package net.hypixel.network.base.connection.packet.proxy.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.base.server.ServerInfo;
import net.ultragrav.serializer.JsonMeta;

import java.util.UUID;

public class RequestMovePlayerServer extends ConnRequest {
    public UUID player;
    public ServerInfo server;
    public boolean silent = false;

    public RequestMovePlayerServer(UUID player, ServerInfo server) {
        this.player = player;
        this.server = server;
    }
    public RequestMovePlayerServer(UUID player, ServerInfo server, boolean silent) {
        this.player = player;
        this.server = server;
        this.silent = silent;
    }

    public RequestMovePlayerServer(JsonMeta meta) {
        this.player = meta.get("player");
        this.server = meta.get("server");
        this.silent = meta.getOrSet("silent", false);
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = new JsonMeta();
        meta.set("player", player);
        meta.set("server", server);
        meta.set("silent", silent);
        return meta;
    }
}
