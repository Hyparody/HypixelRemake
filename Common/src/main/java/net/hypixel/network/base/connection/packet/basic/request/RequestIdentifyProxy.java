package net.hypixel.network.base.connection.packet.basic.request;

import net.hypixel.network.base.server.ServerInfo;
import net.hypixel.network.base.server.ServerState;
import net.hypixel.network.base.connection.ConnRequest;
import net.ultragrav.serializer.Meta;

public class RequestIdentifyProxy extends ConnRequest {
    public ServerInfo serverInfo;
    public ServerState serverState;

    public RequestIdentifyProxy(ServerInfo info, ServerState serverState) {
        this.serverInfo = info;
        this.serverState = serverState;
    }

    public RequestIdentifyProxy(Meta meta) {
        this.serverInfo = meta.get("info");
        this.serverState = meta.get("server_state");
    }

    @Override
    public Meta serialize() {
        Meta meta = new Meta();
        meta.set("info", serverInfo);
        meta.set("server_state", serverState);
        return meta;
    }
}
