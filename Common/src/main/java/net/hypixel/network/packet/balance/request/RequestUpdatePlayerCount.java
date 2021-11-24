package net.hypixel.network.packet.balance.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.packet.PacketInfo;
import net.ultragrav.serializer.JsonMeta;

import java.util.List;
import java.util.UUID;

@PacketInfo(name = "player_count")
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
