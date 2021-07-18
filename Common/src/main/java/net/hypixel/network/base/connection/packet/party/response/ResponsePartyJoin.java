package net.hypixel.network.base.connection.packet.party.response;

import net.hypixel.network.base.connection.ConnResponse;
import net.ultragrav.serializer.Meta;

public class ResponsePartyJoin extends ConnResponse {

    public boolean result;

    public ResponsePartyJoin(boolean result) {
        this.result = result;
    }

    public ResponsePartyJoin(Meta meta) {
        this.result = meta.get("result");
    }

    @Override
    public Meta getData() {
        Meta meta = new Meta();
        meta.set("result", result);
        return meta;
    }
}
