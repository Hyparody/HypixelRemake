package net.hypixel.network.packet.proxy.response;

import net.hypixel.network.base.connection.ConnResponse;
import net.hypixel.network.base.server.ServerInfo;
import net.hypixel.network.packet.PacketInfo;
import net.ultragrav.serializer.JsonMeta;

@PacketInfo(name = "player_join_response")
public class ResponsePlayerJoin extends ConnResponse {
    private JsonMeta data;
    private ServerInfo joinServer;

    public JsonMeta getData() {
        return data;
    }

    public ServerInfo getJoinServer() {
        return joinServer;
    }

    public ResponsePlayerJoin(JsonMeta meta) {
        this.data = meta.get("data");
        JsonMeta m = meta.get("join_server");
        this.joinServer = m == null ? null : ServerInfo.deserialize(m);

    }

    public ResponsePlayerJoin(JsonMeta meta, ServerInfo info) {
        this.data = meta;
        this.joinServer = info;
    }

    @Override
    public JsonMeta serialize() {
        return new JsonMeta()
                .set("data", data)
                .set("join_server", joinServer == null ? null : joinServer.serialize());
    }
}
