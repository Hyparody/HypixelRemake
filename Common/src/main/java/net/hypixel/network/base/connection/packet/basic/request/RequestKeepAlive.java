package net.hypixel.network.base.connection.packet.basic.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.ultragrav.serializer.JsonMeta;

public class RequestKeepAlive extends ConnRequest {

    public RequestKeepAlive() {
    }

    public RequestKeepAlive(JsonMeta meta) {
    }

    @Override
    public JsonMeta serialize() {
        return new JsonMeta();
    }
}
