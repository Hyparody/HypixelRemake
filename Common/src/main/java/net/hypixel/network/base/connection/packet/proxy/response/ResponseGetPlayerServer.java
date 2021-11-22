package net.hypixel.network.base.connection.packet.proxy.response;

import net.hypixel.network.base.connection.ConnResponse;
import net.ultragrav.serializer.JsonMeta;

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
