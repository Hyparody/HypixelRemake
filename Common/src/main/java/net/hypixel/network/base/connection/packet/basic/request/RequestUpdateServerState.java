package net.hypixel.network.base.connection.packet.basic.request;

import net.hypixel.network.base.server.ServerState;
import net.hypixel.network.base.connection.ConnRequest;
import net.ultragrav.serializer.Meta;

public class RequestUpdateServerState extends ConnRequest {

    public ServerState state;

    public RequestUpdateServerState(ServerState state) {
        this.state = state;
    }

    public RequestUpdateServerState(Meta meta) {
        this.state = meta.get("state");
    }

    @Override
    public Meta serialize() {
        Meta meta = new Meta();
        meta.set("state", state);
        return meta;
    }
}
