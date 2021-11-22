package net.hypixel.network.base.connection.packet.proxy.response;

import net.hypixel.network.base.connection.ConnResponse;
import net.ultragrav.serializer.JsonMeta;

public class ResponseMovePlayer extends ConnResponse {

    public boolean result;

    public ResponseMovePlayer(boolean result) {
        this.result = result;
    }

    public ResponseMovePlayer(JsonMeta meta) {
        this.result = meta.get("result");
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = new JsonMeta();
        meta.set("result", result);
        return meta;
    }
}
