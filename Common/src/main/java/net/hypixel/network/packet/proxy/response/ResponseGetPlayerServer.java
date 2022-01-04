package net.hypixel.network.packet.proxy.response;

import lombok.AllArgsConstructor;
import net.hypixel.network.base.connection.ConnResponse;
import net.hypixel.network.base.server.ServerInfo;
import net.hypixel.network.packet.PacketInfo;
import net.ultragrav.serializer.JsonMeta;

@AllArgsConstructor
@PacketInfo(name = "player_server_get_response")
public class ResponseGetPlayerServer extends ConnResponse {
    public ServerInfo server;

    public ResponseGetPlayerServer(JsonMeta meta) {
        this.server = meta.get("server");
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = new JsonMeta();
        meta.set("server", server);
        return meta;
    }
}
