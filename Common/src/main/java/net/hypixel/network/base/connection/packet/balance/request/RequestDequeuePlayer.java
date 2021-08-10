package net.hypixel.network.base.connection.packet.balance.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.ultragrav.serializer.Meta;

import java.util.UUID;

public class RequestDequeuePlayer extends ConnRequest {

    public UUID player;

    public RequestDequeuePlayer(UUID player) {
        this.player = player;
    }

    public RequestDequeuePlayer(Meta meta) {
        this.player = meta.get("player");
    }

    @Override
    public Meta serialize() {
        Meta meta = new Meta();
        meta.set("player", player);
        return meta;
    }
}
