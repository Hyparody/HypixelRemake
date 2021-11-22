package net.hypixel.network.base.connection.packet.basic.request;

import net.hypixel.network.base.server.ServerState;
import net.hypixel.network.base.connection.ConnRequest;
import net.ultragrav.serializer.JsonMeta;

public class RequestUpdateServerState extends ConnRequest {

    public ServerState state;

    public RequestUpdateServerState(ServerState state) {
        this.state = state;
    }

    public RequestUpdateServerState(JsonMeta meta) {
        this.state = meta.get("state");
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = new JsonMeta();
        meta.set("state", state);
        return meta;
    }
}
