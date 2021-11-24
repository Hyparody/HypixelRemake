package net.hypixel.network.packet.playercount.response;

import net.hypixel.network.base.connection.ConnResponse;
import net.hypixel.network.packet.PacketInfo;
import net.ultragrav.serializer.JsonMeta;

@PacketInfo(name = "playercount_network_response")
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
