package net.hypixel.network.packet.servermanager.response;

import net.hypixel.network.base.connection.ConnResponse;
import net.hypixel.network.packet.PacketInfo;
import net.ultragrav.serializer.JsonMeta;

@PacketInfo(name = "server_capacity_response")
public class ResponseGetCapacity extends ConnResponse {
    public int serverCount;
    public int maxCapacity;

    public ResponseGetCapacity(int serverCount, int maxCapacity) {
        this.serverCount = serverCount;
        this.maxCapacity = maxCapacity;
    }

    public ResponseGetCapacity(JsonMeta meta) {
        this.serverCount = meta.get("serverCount");
        this.maxCapacity = meta.get("maxCapacity");
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = new JsonMeta();
        meta.set("serverCount", serverCount);
        meta.set("maxCapacity", maxCapacity);
        return meta;
    }
}
