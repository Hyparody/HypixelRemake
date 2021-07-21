package net.hypixel.network.base.connection.packet.proxy.response;

import net.hypixel.network.base.connection.ConnResponse;
import net.ultragrav.serializer.Meta;

public class ResponseMovePlayer extends ConnResponse {

    public boolean result;

    public ResponseMovePlayer(boolean result) {
        this.result = result;
    }

    public ResponseMovePlayer(Meta meta) {
        this.result = meta.get("result");
    }

    @Override
    public Meta serialize() {
        Meta meta = new Meta();
        meta.set("result", result);
        return meta;
    }
}
