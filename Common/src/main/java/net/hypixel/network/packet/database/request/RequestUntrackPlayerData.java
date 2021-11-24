package net.hypixel.network.packet.database.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.packet.PacketInfo;
import net.ultragrav.serializer.JsonMeta;

import java.util.UUID;

@PacketInfo(name = "player_data_untrack")
public class RequestUntrackPlayerData extends ConnRequest {
    public UUID player;

    public RequestUntrackPlayerData(UUID player) {
        this.player = player;
    }

    public RequestUntrackPlayerData(JsonMeta meta) {
        this.player = meta.get("player");
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = new JsonMeta();
        meta.set("player", player);
        return meta;
    }
}
