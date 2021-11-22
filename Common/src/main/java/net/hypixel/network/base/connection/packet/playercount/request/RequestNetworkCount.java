package net.hypixel.network.base.connection.packet.playercount.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.ultragrav.serializer.JsonMeta;

public class RequestNetworkCount extends ConnRequest {
    public RequestNetworkCount() {
    }

    public RequestNetworkCount(JsonMeta meta) {
    }

    @Override
    public JsonMeta serialize() {
        return new JsonMeta();
    }
}
