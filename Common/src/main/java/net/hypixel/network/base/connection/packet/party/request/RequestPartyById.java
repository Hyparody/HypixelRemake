package net.hypixel.network.base.connection.packet.party.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.ultragrav.serializer.JsonMeta;

import java.util.UUID;

public class RequestPartyById extends ConnRequest {
    public UUID id;

    public RequestPartyById(UUID id) {
        this.id = id;
    }

    public RequestPartyById(JsonMeta meta) {
        this.id = meta.get("id");
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = new JsonMeta();
        meta.set("id", id);
        return meta;
    }
}
