package net.hypixel.network.base.connection.packet.balance.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.ultragrav.serializer.JsonMeta;

import java.util.List;
import java.util.UUID;

public class RequestUpdatePlayerCount extends ConnRequest {
    public int count;

    public List<UUID> joins; //May be null or empty ONLY when sent by non-instances

    public RequestUpdatePlayerCount(int count, List<UUID> joins) {
        this.count = count;
        this.joins = joins;
    }

    public RequestUpdatePlayerCount(JsonMeta meta) {
        this.count = meta.get("count");
        this.joins = meta.get("joins");
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = new JsonMeta();
        meta.set("count", count);
        meta.set("joins", joins);
        return meta;
    }
}
