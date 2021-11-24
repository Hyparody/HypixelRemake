package net.hypixel.network.packet.basic.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.packet.PacketInfo;
import net.ultragrav.serializer.JsonMeta;

@PacketInfo(name = "keep_alive")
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
