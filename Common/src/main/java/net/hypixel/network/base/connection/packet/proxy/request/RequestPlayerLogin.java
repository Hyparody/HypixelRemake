package net.hypixel.network.base.connection.packet.proxy.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.ultragrav.serializer.Meta;

import java.util.UUID;

public class RequestPlayerLogin extends ConnRequest {
    public UUID id;
    public String name;

    public RequestPlayerLogin(UUID id, String name) {
        this.id = id;
        this.name = name;
    }

    public RequestPlayerLogin(Meta meta) {
        this.id = meta.get("id");
        this.name = meta.get("name");
    }

    @Override
    public Meta serialize() {
        Meta meta = new Meta();
        meta.set("id", id);
        meta.set("name", name);
        return meta;
    }
}
