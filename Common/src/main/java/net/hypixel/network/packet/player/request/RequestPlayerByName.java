package net.hypixel.network.packet.player.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.packet.PacketInfo;
import net.ultragrav.serializer.JsonMeta;

import java.util.List;

@PacketInfo(name = "player_by_name")
public class RequestPlayerByName extends ConnRequest {
    public String name;
    public List<String> requestedData;

    public RequestPlayerByName(String name, List<String> requestedData) {
        this.name = name;
        this.requestedData = requestedData;
    }

    public RequestPlayerByName(JsonMeta meta) {
        this.name = meta.get("name");
        this.requestedData = meta.get("req_data");
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = new JsonMeta();
        meta.set("name", name);
        meta.set("req_data", requestedData);
        return meta;
    }
}
