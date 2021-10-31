package net.hypixel.network.base.connection.packet.proxy.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.ultragrav.serializer.Meta;

import java.util.UUID;

//Notification
public class RequestPlayerQuit extends ConnRequest {

    public UUID id;

    public RequestPlayerQuit(UUID id) {
        this.id = id;
    }

    public RequestPlayerQuit(Meta meta) {
        this.id = meta.get("id");
    }

    @Override
    public Meta serialize() {
        Meta meta = new Meta();
        meta.set("id", id);
        return meta;
    }
}
