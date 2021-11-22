package net.hypixel.network.base.connection.packet.servermanager.response;

import net.hypixel.network.base.connection.ConnResponse;
import net.ultragrav.serializer.GravSerializer;
import net.ultragrav.serializer.JsonMeta;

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
