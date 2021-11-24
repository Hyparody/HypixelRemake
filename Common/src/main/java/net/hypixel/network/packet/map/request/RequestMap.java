package net.hypixel.network.packet.map.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.packet.PacketInfo;
import net.ultragrav.serializer.JsonMeta;

@PacketInfo(name = "get_map")
public class RequestMap extends ConnRequest {

    public final String mapName;

    public RequestMap(String mapName) {
        this.mapName = mapName;
    }

    public RequestMap(JsonMeta meta) {
        this.mapName = meta.get("name");
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = new JsonMeta();
        meta.set("name", mapName);
        return meta;
    }
}
