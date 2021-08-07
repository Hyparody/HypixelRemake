package net.hypixel.network.base.connection.packet.player.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.ultragrav.serializer.Meta;

import java.util.List;

public class RequestPlayerByName extends ConnRequest {
    public String name;
    public List<String> requestedData;

    public RequestPlayerByName(String name, List<String> requestedData) {
        this.name = name;
        this.requestedData = requestedData;
    }

    public RequestPlayerByName(Meta meta) {
        this.name = meta.get("name");
        this.requestedData = meta.get("req_data");
    }

    @Override
    public Meta serialize() {
        Meta meta = new Meta();
        meta.set("name", name);
        meta.set("req_data", requestedData);
        return meta;
    }
}
