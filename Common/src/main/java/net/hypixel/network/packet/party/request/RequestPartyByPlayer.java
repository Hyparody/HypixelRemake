package net.hypixel.network.packet.party.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.packet.PacketInfo;
import net.ultragrav.serializer.JsonMeta;

import java.util.UUID;

@PacketInfo(name = "party_by_player")
public class RequestPartyByPlayer extends ConnRequest {

    public UUID player;

    public RequestPartyByPlayer(UUID player) {
        this.player = player;
    }

    public RequestPartyByPlayer(JsonMeta meta) {
        this.player = meta.get("player");
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = new JsonMeta();
        meta.set("player", player);
        return meta;
    }
}
