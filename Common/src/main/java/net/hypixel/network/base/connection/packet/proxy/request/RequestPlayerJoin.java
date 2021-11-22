package net.hypixel.network.base.connection.packet.proxy.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.ultragrav.serializer.JsonMeta;

import java.util.UUID;

//Notification
public class RequestPlayerJoin extends ConnRequest {
    public UUID id;
    public String name;

    public RequestPlayerJoin(UUID id, String name) {
        this.id = id;
        this.name = name;
    }

    public RequestPlayerJoin(JsonMeta meta) {
        this.id = meta.get("id");
        this.name = meta.get("name");
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = new JsonMeta();
        meta.set("id", id);
        meta.set("name", name);
        return meta;
    }
}
