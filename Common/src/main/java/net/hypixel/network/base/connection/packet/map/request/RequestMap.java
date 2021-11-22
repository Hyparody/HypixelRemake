package net.hypixel.network.base.connection.packet.map.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.ultragrav.serializer.JsonMeta;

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
