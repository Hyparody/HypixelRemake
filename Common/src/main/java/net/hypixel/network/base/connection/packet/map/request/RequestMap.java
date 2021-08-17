package net.hypixel.network.base.connection.packet.map.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.ultragrav.serializer.Meta;

public class RequestMap extends ConnRequest {

    public final String mapName;

    public RequestMap(String mapName) {
        this.mapName = mapName;
    }

    public RequestMap(Meta meta) {
        this.mapName = meta.get("name");
    }

    @Override
    public Meta serialize() {
        Meta meta = new Meta();
        meta.set("name", mapName);
        return meta;
    }
}
