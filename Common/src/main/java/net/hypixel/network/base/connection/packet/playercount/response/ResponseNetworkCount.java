package net.hypixel.network.base.connection.packet.playercount.response;

import net.hypixel.network.base.connection.ConnResponse;
import net.ultragrav.serializer.Meta;

public class ResponseNetworkCount extends ConnResponse {
    public int players;

    public ResponseNetworkCount(int players) {
        this.players = players;
    }

    public ResponseNetworkCount(Meta meta) {
        this.players = meta.get("players");
    }

    @Override
    public Meta serialize() {
        Meta meta = new Meta();
        meta.set("players", this.players);
        return meta;
    }
}
