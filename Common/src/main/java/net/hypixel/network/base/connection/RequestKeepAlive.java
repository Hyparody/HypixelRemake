package net.hypixel.network.base.connection;

import net.ultragrav.serializer.Meta;

public class RequestKeepAlive extends ConnRequest {

    public RequestKeepAlive() {
    }

    public RequestKeepAlive(Meta meta) {
    }

    @Override
    public Meta getData() {
        return new Meta();
    }
}
