package net.hypixel.network.base.connection.packet.basic.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.ultragrav.serializer.Meta;

//Notification
public class RequestDisconnect extends ConnRequest {
    public String reason;

    public RequestDisconnect(String reason) {
        this.reason = reason;
    }

    public RequestDisconnect(Meta meta) {
        this.reason = meta.get("reason");
    }

    @Override
    public Meta serialize() {
        Meta meta = new Meta();
        meta.set("reason", reason);
        return meta;
    }
}
