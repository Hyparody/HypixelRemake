package net.hypixel.network.packet.basic.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.packet.PacketInfo;
import net.ultragrav.serializer.JsonMeta;

@PacketInfo(name = "server_shutdown")
public class RequestServerShutdown extends ConnRequest {
    public final boolean force;
    public final String reason;

    public RequestServerShutdown(String reason) {
        this.force = false;
        this.reason = reason;
    }
    public RequestServerShutdown(boolean force, String reason) {
        this.force = true;
        this.reason = reason;
    }

    public RequestServerShutdown(JsonMeta meta) {
        force = meta.get("force");
        reason = meta.get("reason");
    }

    public String getReason() {
        return reason;
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = new JsonMeta();
        meta.set("force", force);
        meta.set("reason", reason);
        return meta;
    }
}
