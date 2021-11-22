package net.hypixel.network.base.connection.packet.basic.request;

import net.hypixel.network.base.server.ServerState;
import net.hypixel.network.base.server.ServerType;
import net.hypixel.network.base.connection.ConnRequest;
import net.ultragrav.serializer.JsonMeta;

public class RequestIdentifyServerManager extends ConnRequest {
    public ServerType type;
    public int capacity;
    public ServerState serverState;

    public String ip;

    public RequestIdentifyServerManager(ServerType type, int capacity, ServerState serverState) {
        this(type, capacity, serverState, null);
    }
    public RequestIdentifyServerManager(ServerType type, int capacity, ServerState serverState, String ip) {
        this.type = type;
        this.capacity = capacity;
        this.serverState = serverState;

        this.ip = ip;
    }

    public RequestIdentifyServerManager(JsonMeta meta) {
        this.type = meta.get("type");
        this.capacity = meta.get("capacity");
        this.serverState = meta.get("server_state");

        this.ip = meta.get("ip");
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = new JsonMeta();
        meta.set("type", type);
        meta.set("capacity", capacity);
        meta.set("server_state", serverState);

        meta.set("ip", this.ip);

        return meta;
    }
}
