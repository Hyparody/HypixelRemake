package net.hypixel.network.packet.balance.request;

import lombok.AllArgsConstructor;
import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.packet.PacketInfo;
import net.ultragrav.serializer.JsonMeta;

import java.util.UUID;

/**
 * Sends a player to the last mini-game server they were assigned.
 */
@AllArgsConstructor
@PacketInfo(name = "send_last_mini")
public class RequestSendLastMini extends ConnRequest {
    private UUID playerId;

    public RequestSendLastMini(JsonMeta meta) {
        playerId = meta.get("player_id");
    }

    public UUID getPlayerId() {
        return playerId;
    }

    @Override
    public JsonMeta serialize() {
        return new JsonMeta().set("player_id", playerId);
    }
}
