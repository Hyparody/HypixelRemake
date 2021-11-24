package net.hypixel.network.packet.proxy.response;

import net.hypixel.network.base.connection.ConnResponse;
import net.hypixel.network.packet.PacketInfo;
import net.ultragrav.serializer.JsonMeta;

@PacketInfo(name = "move_response")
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
