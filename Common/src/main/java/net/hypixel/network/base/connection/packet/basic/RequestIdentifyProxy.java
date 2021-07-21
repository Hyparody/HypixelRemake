package net.hypixel.network.base.connection.packet.basic;

import net.hypixel.network.base.ServerState;
import net.hypixel.network.base.connection.ConnRequest;
import net.ultragrav.serializer.Meta;

public class RequestIdentifyProxy extends ConnRequest {

    public String name;
    public ServerState serverState;

    public RequestIdentifyProxy(String name, ServerState serverState) {
        this.name = name;
        this.serverState = serverState;
    }

    public RequestIdentifyProxy(Meta meta) {
        this.name = meta.get("name");
        this.serverState = meta.get("server_state");
    }

    @Override
    public Meta serialize() {
        Meta meta = new Meta();
        meta.set("name", name);
        meta.set("server_state", serverState);
        return meta;
    }
}
