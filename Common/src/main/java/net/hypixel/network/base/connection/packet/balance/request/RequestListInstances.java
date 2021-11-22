package net.hypixel.network.base.connection.packet.balance.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.ultragrav.serializer.JsonMeta;

public class RequestListInstances extends ConnRequest {

    public RequestListInstances() {}
    public RequestListInstances(JsonMeta meta) {}

    @Override
    public JsonMeta serialize() {
        return new JsonMeta();
    }

}
