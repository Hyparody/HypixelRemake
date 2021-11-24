package net.hypixel.network.packet.proxy.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.packet.PacketInfo;
import net.ultragrav.serializer.JsonMeta;

import java.util.UUID;

/**
 * Response to RequestMovePlayerServer and RequestMovePlayerPlayer
 */
@PacketInfo(name = "move_pp")
public class RequestMovePlayerPlayer extends ConnRequest {
    public UUID player;
    public UUID destinationPlayer;

    public RequestMovePlayerPlayer(UUID player, UUID destinationPlayer) {
        this.player = player;
        this.destinationPlayer = destinationPlayer;
    }

    public RequestMovePlayerPlayer(JsonMeta meta) {
        this.player = meta.get("player");
        this.destinationPlayer = meta.get("player2");
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = new JsonMeta();
        meta.set("player", player);
        meta.set("player2", destinationPlayer);
        return meta;
    }
}
