package net.hypixel.network.base.connection.packet.basic.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.ultragrav.serializer.Meta;

public class RequestServerShutdown extends ConnRequest {

    private final String reason;

    public RequestServerShutdown(String reason) {
        this.reason = reason;
    }

    public RequestServerShutdown(Meta meta) {
        reason = meta.get("reason");
    }

    public String getReason() {
        return reason;
    }

    @Override
    public Meta serialize() {
        Meta meta = new Meta();
        meta.set("reason", reason);
        return meta;
    }
}
