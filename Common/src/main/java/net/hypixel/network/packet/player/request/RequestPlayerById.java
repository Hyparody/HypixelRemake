package net.hypixel.network.packet.player.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.packet.PacketInfo;
import net.ultragrav.serializer.JsonMeta;

import java.util.List;
import java.util.UUID;

@PacketInfo(name = "player_by_id")
public class RequestPlayerById extends ConnRequest {
    public UUID id;
    public List<String> requestedData;

    public RequestPlayerById(UUID id, List<String> requestedData) {
        this.id = id;
        this.requestedData = requestedData;
    }

    public RequestPlayerById(JsonMeta meta) {
        this.id = meta.get("id");
        this.requestedData = meta.get("req_data");
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = new JsonMeta();
        meta.set("id", id);
        meta.set("req_data", requestedData);
        return meta;
    }
}
