package net.hypixel.network.packet.goliath.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.base.server.ServerState;
import net.hypixel.network.base.server.ServerType;
import net.hypixel.network.packet.PacketInfo;
import net.ultragrav.serializer.JsonMeta;

@PacketInfo(name = "goliath_identify")
public class RequestIdentifyGoliath extends ConnRequest {
    public RequestIdentifyGoliath() {

    }

    public RequestIdentifyGoliath(JsonMeta meta) {
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = new JsonMeta();
        return meta;
    }
}
