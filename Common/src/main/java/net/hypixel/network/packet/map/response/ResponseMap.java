package net.hypixel.network.packet.map.response;

import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.base.connection.ConnResponse;
import net.hypixel.network.base.map.HypixelMap;
import net.hypixel.network.packet.PacketInfo;
import net.ultragrav.serializer.JsonMeta;

@PacketInfo(name = "map_response")
public class ResponseMap extends ConnResponse {

    public final HypixelMap map;

    public ResponseMap(HypixelMap map) {
        this.map = map;
    }

    public ResponseMap(JsonMeta meta) {
        this.map = meta.get("map");
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = new JsonMeta();
        meta.set("map", map);
        return meta;
    }
}
