package net.hypixel.network.base.connection.packet.basic.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.ultragrav.serializer.Meta;

public class RequestKeepAlive extends ConnRequest {

    public RequestKeepAlive() {
    }

    public RequestKeepAlive(Meta meta) {
    }

    @Override
    public Meta serialize() {
        return new Meta();
    }
}
