package net.hypixel.network.base.connection.packet.balance.response;

import net.hypixel.network.base.connection.ConnResponse;
import net.ultragrav.serializer.JsonMeta;

public class ResponseQueuePlayer extends ConnResponse {
    // TODO: Add server info if success

    public Result result;

    public ResponseQueuePlayer(Result result) {
        this.result = result;
    }

    public ResponseQueuePlayer(JsonMeta meta) {
        this.result = meta.get("result");
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = new JsonMeta();
        meta.set("result", result);
        return meta;
    }

    public enum Result {
        SUCCESS,
        NOT_PARTY_LEADER,
        PARTY_TOO_LARGE,
        INVALID_MODE,
        INVALID_PLAYER
    }
}
