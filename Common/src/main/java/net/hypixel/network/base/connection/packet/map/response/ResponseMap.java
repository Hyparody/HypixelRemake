package net.hypixel.network.base.connection.packet.map.response;

import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.base.connection.ConnResponse;
import net.hypixel.network.base.map.HypixelMap;
import net.ultragrav.serializer.Meta;

public class ResponseMap extends ConnResponse {

    private final HypixelMap map;

    public ResponseMap(HypixelMap map) {
        this.map = map;
    }

    public ResponseMap(Meta meta) {
        this.map = meta.get("map");
    }

    @Override
    public Meta serialize() {
        Meta meta = new Meta();
        meta.set("map", map);
        return meta;
    }
}
