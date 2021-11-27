package net.hypixel.network.packet.basic.request;

import lombok.AllArgsConstructor;
import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.base.server.ServerInfo;
import net.hypixel.network.base.server.ServerState;
import net.hypixel.network.packet.PacketInfo;
import net.ultragrav.serializer.JsonMeta;

@AllArgsConstructor
@PacketInfo(name = "identify_map_edit")
public class RequestIdentifyMapedit extends ConnRequest {
    public ServerInfo serverInfo;
    public ServerState serverState;
    public String map;

    public RequestIdentifyMapedit(JsonMeta meta) {
        this.serverInfo = meta.get("info");
        this.serverState = meta.get("server_state");
        this.map = meta.get("map");
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = new JsonMeta();
        meta.set("info", serverInfo);
        meta.set("server_state", serverState);
        meta.set("map", map);
        return meta;
    }
}
