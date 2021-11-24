package net.hypixel.network.packet.playercount.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.packet.PacketInfo;
import net.ultragrav.serializer.JsonMeta;

@PacketInfo(name = "playercount_network")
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
