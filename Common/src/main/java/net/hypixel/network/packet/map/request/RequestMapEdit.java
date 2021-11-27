package net.hypixel.network.packet.map.request;

import lombok.AllArgsConstructor;
import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.packet.PacketInfo;
import net.ultragrav.serializer.JsonMeta;

import java.util.UUID;

@AllArgsConstructor
@PacketInfo(name = "map_edit")
public class RequestMapEdit extends ConnRequest {
    public final String mapName;
    public final UUID player;

    public RequestMapEdit(JsonMeta meta) {
        this.mapName = meta.get("mapName");
        this.player = meta.get("player");
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = new JsonMeta();
        meta.set("mapName", mapName);
        meta.set("player", player);
        return meta;
    }
}
