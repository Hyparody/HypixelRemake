package net.hypixel.network.base.connection.packet.balance.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.ultragrav.serializer.Meta;

import java.util.UUID;

public class RequestUpdatePlayerServer extends ConnRequest {

    private UUID playerId;

    public RequestUpdatePlayerServer(UUID playerId) {
        this.playerId = playerId;
    }

    public UUID getPlayerId() {
        return playerId;
    }

    public RequestUpdatePlayerServer(Meta meta) {
        this.playerId = meta.get("playerId");
    }

    @Override
    public Meta serialize() {
        Meta meta = new Meta();
        meta.set("playerId", playerId);
        return meta;
    }
}
