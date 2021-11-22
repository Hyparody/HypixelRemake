package net.hypixel.network.base.connection.packet.servermanager.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.ultragrav.serializer.JsonMeta;

public class RequestServerManagerListServers extends ConnRequest {

    public RequestServerManagerListServers() {
    }

    public RequestServerManagerListServers(JsonMeta meta) {}

    @Override
    public JsonMeta serialize() {
        return new JsonMeta();
    }
}
