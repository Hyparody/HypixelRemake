package net.hypixel.network.packet.basic.request;

import net.hypixel.network.base.server.ServerInfo;
import net.hypixel.network.base.server.ServerState;
import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.packet.PacketInfo;
import net.ultragrav.serializer.JsonMeta;

@PacketInfo(name = "identify_proxy")
public class RequestIdentifyProxy extends ConnRequest {
    public ServerInfo serverInfo;
    public ServerState serverState;

    public RequestIdentifyProxy(ServerInfo info, ServerState serverState) {
        this.serverInfo = info;
        this.serverState = serverState;
    }

    public RequestIdentifyProxy(JsonMeta meta) {
        this.serverInfo = meta.get("info");
        this.serverState = meta.get("server_state");
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = new JsonMeta();
        meta.set("info", serverInfo);
        meta.set("server_state", serverState);
        return meta;
    }
}
