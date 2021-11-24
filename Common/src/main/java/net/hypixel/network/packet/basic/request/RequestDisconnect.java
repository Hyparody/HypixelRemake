package net.hypixel.network.packet.basic.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.packet.PacketInfo;
import net.ultragrav.serializer.JsonMeta;

@PacketInfo(name = "disconnect")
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
