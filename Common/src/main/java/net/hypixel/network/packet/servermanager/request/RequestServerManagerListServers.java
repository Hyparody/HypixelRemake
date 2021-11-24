package net.hypixel.network.packet.servermanager.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.packet.PacketInfo;
import net.ultragrav.serializer.JsonMeta;

@PacketInfo(name = "list_servermanager_servers")
public class RequestServerManagerListServers extends ConnRequest {

    public RequestServerManagerListServers() {
    }

    public RequestServerManagerListServers(JsonMeta meta) {}

    @Override
    public JsonMeta serialize() {
        return new JsonMeta();
    }
}
