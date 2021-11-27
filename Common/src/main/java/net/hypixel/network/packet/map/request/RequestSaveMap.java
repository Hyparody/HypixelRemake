package net.hypixel.network.packet.map.request;

import lombok.AllArgsConstructor;
import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.packet.PacketInfo;
import net.ultragrav.serializer.JsonMeta;

import java.util.UUID;

@AllArgsConstructor
@PacketInfo(name = "save_map")
public class RequestSaveMap extends ConnRequest {
    public final String mapName;
    public final byte[] newData;

    public RequestSaveMap(JsonMeta meta) {
        this.mapName = meta.get("mapName");
        this.newData = meta.get("newData");
    }

    @Override
    public JsonMeta serialize() {
        return new JsonMeta()
                .set("mapName", mapName)
                .set("newData", newData);
    }
}
