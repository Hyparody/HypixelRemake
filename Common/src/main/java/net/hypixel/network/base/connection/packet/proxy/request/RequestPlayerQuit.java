package net.hypixel.network.base.connection.packet.proxy.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.ultragrav.serializer.JsonMeta;

import java.util.UUID;

//Notification
public class RequestPlayerQuit extends ConnRequest {

    public UUID id;

    public RequestPlayerQuit(UUID id) {
        this.id = id;
    }

    public RequestPlayerQuit(JsonMeta meta) {
        this.id = meta.get("id");
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = new JsonMeta();
        meta.set("id", id);
        return meta;
    }
}
