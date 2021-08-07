package net.hypixel.network.base.connection.packet.player.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.ultragrav.serializer.Meta;

import java.util.List;
import java.util.UUID;

public class RequestPlayerById extends ConnRequest {

    public UUID id;
    public List<String> requestedData;

    public RequestPlayerById(UUID id, List<String> requestedData) {
        this.id = id;
        this.requestedData = requestedData;
    }

    public RequestPlayerById(Meta meta) {
        this.id = meta.get("id");
        this.requestedData = meta.get("req_data");
    }

    @Override
    public Meta serialize() {
        Meta meta = new Meta();
        meta.set("id", id);
        meta.set("req_data", requestedData);
        return meta;
    }
}
