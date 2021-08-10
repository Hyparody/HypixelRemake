package net.hypixel.network.base.connection.packet.balance.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.base.game.GameMode;
import net.hypixel.network.base.game.GameType;
import net.ultragrav.serializer.Meta;

import java.util.UUID;

public class RequestQueuePlayer extends ConnRequest {
    public UUID player;
    public GameMode mode;

    public RequestQueuePlayer(UUID player, GameMode mode) {
        this.player = player;
        this.mode = mode;
    }

    public RequestQueuePlayer(Meta meta) {
        this.player = meta.get("player");
        this.mode = meta.get("mode");
    }

    @Override
    public Meta serialize() {
        Meta meta = new Meta();
        meta.set("player", player);
        meta.set("mode", mode);
        return meta;
    }
}
