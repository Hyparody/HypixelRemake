package net.hypixel.network.packet.player.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.packet.PacketInfo;
import net.ultragrav.serializer.JsonMeta;

import java.util.List;
import java.util.UUID;

@PacketInfo(name = "player_by_name_bulk")
public class RequestPlayerByNameBulk extends ConnRequest {
    public List<String> names;
    public List<String> requestedData;

    public RequestPlayerByNameBulk(List<String> names, List<String> requestedData) {
        this.names = names;
        this.requestedData = requestedData;
    }

    public RequestPlayerByNameBulk(JsonMeta meta) {
        this.names = meta.get("names");
        this.requestedData = meta.get("req_data");
    }

    @Override
    public JsonMeta serialize() {
        return new JsonMeta()
                .set("names", names)
                .set("req_data", requestedData);
    }
}
