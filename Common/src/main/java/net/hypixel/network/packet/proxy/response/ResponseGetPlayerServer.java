package net.hypixel.network.packet.proxy.response;

import net.hypixel.network.base.connection.ConnResponse;
import net.hypixel.network.packet.PacketInfo;
import net.ultragrav.serializer.JsonMeta;

@PacketInfo(name = "player_server_get_response")
public class ResponseGetPlayerServer extends ConnResponse {

    public String server;

    public ResponseGetPlayerServer(String server) {
        this.server = server;
    }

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
