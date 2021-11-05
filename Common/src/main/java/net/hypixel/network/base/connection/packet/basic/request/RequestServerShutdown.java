package net.hypixel.network.base.connection.packet.basic.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.ultragrav.serializer.Meta;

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

    public RequestServerShutdown(Meta meta) {
        force = meta.get("force");
        reason = meta.get("reason");
    }

    public String getReason() {
        return reason;
    }

    @Override
    public Meta serialize() {
        Meta meta = new Meta();
        meta.set("force", force);
        meta.set("reason", reason);
        return meta;
    }
}
