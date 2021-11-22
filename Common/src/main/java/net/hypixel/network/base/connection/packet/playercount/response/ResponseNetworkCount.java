package net.hypixel.network.base.connection.packet.playercount.response;

import net.hypixel.network.base.connection.ConnResponse;
import net.ultragrav.serializer.JsonMeta;

public class ResponseNetworkCount extends ConnResponse {
    public int players;

    public ResponseNetworkCount(int players) {
        this.players = players;
    }

    public ResponseNetworkCount(JsonMeta meta) {
        this.players = meta.get("players");
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = new JsonMeta();
        meta.set("players", this.players);
        return meta;
    }
}
