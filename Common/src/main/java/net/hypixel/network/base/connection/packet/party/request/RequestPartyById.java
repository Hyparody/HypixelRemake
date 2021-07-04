package net.hypixel.network.base.connection.packet.party.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.ultragrav.serializer.Meta;

import java.util.UUID;

public class RequestPartyById extends ConnRequest {
    public UUID id;

    public RequestPartyById(UUID player) {
        this.id = player;
    }

    public RequestPartyById(Meta meta) {
        this.id = meta.get("id");
    }

    @Override
    public Meta getData() {
        Meta meta = new Meta();
        meta.set("id", id);
        return meta;
    }
}
