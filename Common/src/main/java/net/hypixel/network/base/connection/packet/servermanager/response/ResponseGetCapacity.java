package net.hypixel.network.base.connection.packet.servermanager.response;

import net.hypixel.network.base.connection.ConnResponse;
import net.ultragrav.serializer.GravSerializer;
import net.ultragrav.serializer.Meta;

public class ResponseGetCapacity extends ConnResponse {
    public int serverCount;
    public int maxCapacity;

    public ResponseGetCapacity(int serverCount, int maxCapacity) {
        this.serverCount = serverCount;
        this.maxCapacity = maxCapacity;
    }

    public ResponseGetCapacity(Meta meta) {
        this.serverCount = meta.get("serverCount");
        this.maxCapacity = meta.get("maxCapacity");
    }

    @Override
    public Meta serialize() {
        Meta meta = new Meta();
        meta.set("serverCount", serverCount);
        meta.set("maxCapacity", maxCapacity);
        return meta;
    }
}
