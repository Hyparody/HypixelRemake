package net.hypixel.network.base.connection.packet.balance.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.ultragrav.serializer.Meta;

import java.util.List;
import java.util.UUID;

public class RequestUpdatePlayerCount extends ConnRequest {
    public int count;

    public List<UUID> joins; //May be null or empty ONLY when sent by non-instances

    public RequestUpdatePlayerCount(int count, List<UUID> joins) {
        this.count = count;
        this.joins = joins;
    }

    public RequestUpdatePlayerCount(Meta meta) {
        this.count = meta.get("count");
        this.joins = meta.get("joins");
    }

    @Override
    public Meta serialize() {
        Meta meta = new Meta();
        meta.set("count", count);
        meta.set("joins", joins);
        return meta;
    }
}
