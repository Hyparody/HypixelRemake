package net.hypixel.network.packet.balance.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.base.game.GameMode;
import net.hypixel.network.base.game.GameType;
import net.hypixel.network.packet.PacketInfo;
import net.ultragrav.serializer.JsonMeta;

import java.util.UUID;

@PacketInfo(name = "queue_player")
public class RequestQueuePlayer extends ConnRequest {
    public UUID player;
    public GameMode mode;

    public RequestQueuePlayer(UUID player, GameMode mode) {
        this.player = player;
        this.mode = mode;
    }

    public RequestQueuePlayer(JsonMeta meta) {
        this.player = meta.get("player");
        this.mode = meta.get("mode");
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = new JsonMeta();
        meta.set("player", player);
        meta.set("mode", mode);
        return meta;
    }
}
