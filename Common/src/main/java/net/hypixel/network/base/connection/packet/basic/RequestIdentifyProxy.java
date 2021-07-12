package net.hypixel.network.base.connection.packet.basic;

import net.hypixel.network.base.ServerState;
import net.hypixel.network.base.connection.ConnRequest;
import net.ultragrav.serializer.Meta;

public class RequestIdentifyProxy extends ConnRequest {

    public String name;
    public String mode;
    public ServerState serverState;

    public RequestIdentifyProxy(String name, String mode, ServerState serverState) {
        this.name = name;
        this.mode = mode;
        this.serverState = serverState;
    }

    public RequestIdentifyProxy(Meta meta) {
        this.name = meta.get("name");
        this.mode = meta.get("mode");
        this.serverState = meta.get("server_state");
    }

    @Override
    public Meta getData() {
        Meta meta = new Meta();
        meta.set("name", name);
        meta.set("mode", mode);
        meta.set("server_state", serverState);
        return meta;
    }
}
