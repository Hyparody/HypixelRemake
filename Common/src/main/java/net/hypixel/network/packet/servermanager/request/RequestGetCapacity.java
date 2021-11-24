package net.hypixel.network.packet.servermanager.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.packet.PacketInfo;
import net.ultragrav.serializer.JsonMeta;

@PacketInfo(name = "get_server_capacity")
public class RequestGetCapacity extends ConnRequest {
    public RequestGetCapacity(JsonMeta meta) {}

    @Override
    public JsonMeta serialize() {
        return new JsonMeta();
    }
}
