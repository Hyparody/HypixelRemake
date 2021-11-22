package net.hypixel.network.base.connection.packet.basic.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.ultragrav.serializer.JsonMeta;

//Notification
public class RequestDisconnect extends ConnRequest {
    public String reason;

    public RequestDisconnect(String reason) {
        this.reason = reason;
    }

    public RequestDisconnect(JsonMeta meta) {
        this.reason = meta.get("reason");
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = new JsonMeta();
        meta.set("reason", reason);
        return meta;
    }
}
