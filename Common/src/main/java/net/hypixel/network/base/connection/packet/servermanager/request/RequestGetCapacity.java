package net.hypixel.network.base.connection.packet.servermanager.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.ultragrav.serializer.JsonMeta;
import net.ultragrav.serializer.JsonMeta;

public class RequestGetCapacity extends ConnRequest {
    public RequestGetCapacity(JsonMeta meta) {}

    @Override
    public JsonMeta serialize() {
        return new JsonMeta();
    }
}
