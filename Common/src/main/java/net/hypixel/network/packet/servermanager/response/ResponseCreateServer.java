package net.hypixel.network.packet.servermanager.response;

import lombok.AllArgsConstructor;
import net.hypixel.network.base.server.ServerInfo;
import net.hypixel.network.base.connection.ConnResponse;
import net.hypixel.network.packet.PacketInfo;
import net.ultragrav.serializer.JsonMeta;

@AllArgsConstructor
@PacketInfo(name = "create_server_response")
public class ResponseCreateServer extends ConnResponse {
    public final boolean success;
    public final int serverCount;
    public final ServerInfo info;

    public ResponseCreateServer(JsonMeta meta) {
        this.success = meta.get("success");
        this.serverCount = meta.get("serverCount");
        this.info = meta.get("info");
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = new JsonMeta();
        meta.set("success", this.success);
        meta.set("serverCount", this.serverCount);
        meta.set("info", this.info);
        return meta;
    }
}
