package net.hypixel.network.base.connection.packet.balance.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.base.game.GameType;
import net.ultragrav.serializer.Meta;

import java.util.UUID;

public class RequestQueuePlayer extends ConnRequest {
    public UUID player;
    public GameType type;

    public RequestQueuePlayer(UUID player, GameType type) {
        this.player = player;
        this.type = type;
    }

    public RequestQueuePlayer(Meta meta) {
        this.player = meta.get("player");
        this.type = meta.get("type");
    }

    @Override
    public Meta serialize() {
        Meta meta = new Meta();
        meta.set("player", player);
        meta.set("type", type);
        return meta;
    }
}
