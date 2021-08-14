package net.hypixel.network.base.connection.packet.database.response;

import lombok.AllArgsConstructor;
import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.base.connection.ConnResponse;
import net.ultragrav.serializer.Meta;

import java.util.UUID;

@AllArgsConstructor
public class ResponseTrackPlayerData extends ConnResponse {
    public UUID player;
    public boolean tracking;

    public ResponseTrackPlayerData(Meta meta) {
        this.player = meta.get("player");
        this.tracking = meta.get("tracking");
    }

    @Override
    public Meta serialize() {
        Meta meta = new Meta();
        meta.set("player", player);
        meta.set("tracking", tracking);
        return meta;
    }
}
