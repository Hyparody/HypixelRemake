package net.hypixel.network.packet.database.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.packet.PacketInfo;
import net.ultragrav.serializer.JsonMeta;
import net.ultragrav.serializer.JsonMeta;

import java.util.UUID;

@PacketInfo(name = "player_data_update")
public class RequestUpdatePlayerData extends ConnRequest {
    public UUID player;
    public JsonMeta reduced;

    public RequestUpdatePlayerData(UUID player, JsonMeta reduced) {
        this.player = player;
        this.reduced = reduced;
    }

    public RequestUpdatePlayerData(JsonMeta meta) {
        this.player = meta.get("player");
        this.reduced = meta.get("edits");
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = new JsonMeta();
        meta.set("player", player);
        meta.set("edits", reduced);
        return meta;
    }
}
