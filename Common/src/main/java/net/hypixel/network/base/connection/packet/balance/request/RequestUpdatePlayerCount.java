package net.hypixel.network.base.connection.packet.balance.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.ultragrav.serializer.Meta;

public class RequestUpdatePlayerCount extends ConnRequest {
    public int count;

    public RequestUpdatePlayerCount(int count) {
        this.count = count;
    }

    public RequestUpdatePlayerCount(Meta meta) {
        this.count = meta.get("count");
    }

    @Override
    public Meta serialize() {
        Meta meta = new Meta();
        meta.set("count", count);
        return meta;
    }
}
