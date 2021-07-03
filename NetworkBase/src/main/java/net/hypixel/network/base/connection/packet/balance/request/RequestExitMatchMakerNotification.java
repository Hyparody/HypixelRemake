package net.hypixel.network.base.connection.packet.balance.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.ultragrav.serializer.Meta;

/**
 * Usually sent from master control to instance to notify it that it has kicked it from the match maker
 */
public class RequestExitMatchMakerNotification extends ConnRequest {
    private String reason;

    public RequestExitMatchMakerNotification(String reason) {
        this.reason = reason;
    }

    public RequestExitMatchMakerNotification(Meta meta) {
        this.reason = meta.get("reason");
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    @Override
    public Meta getData() {
        Meta meta = new Meta();
        meta.set("reason", reason);
        return meta;
    }
}
