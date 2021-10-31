package net.hypixel.network.base.connection.packet.playercount.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.ultragrav.serializer.Meta;

public class RequestNetworkCount extends ConnRequest {
    public RequestNetworkCount() {
    }

    public RequestNetworkCount(Meta meta) {
    }

    @Override
    public Meta serialize() {
        return new Meta();
    }
}
