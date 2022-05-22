package net.hypixel.network.packet.party.request;

import lombok.AllArgsConstructor;
import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.packet.PacketInfo;
import net.hypixel.network.packet.party.PartyPlayerInfo;
import net.hypixel.player.BasePlayerInfo;
import net.ultragrav.serializer.JsonMeta;

import java.util.UUID;

// master -> proxy
@AllArgsConstructor
@PacketInfo(name = "party_join_notice")
public class RequestPartyJoinNotice extends ConnRequest {
    public UUID partyId;
    public PartyPlayerInfo player;
    public boolean force;

    public RequestPartyJoinNotice(JsonMeta meta) {
        this.partyId = meta.get("party_id");
        this.player = meta.get("player");
        this.force = meta.get("force");
    }

    @Override
    public JsonMeta serialize() {
        return new JsonMeta()
                .set("party_id", partyId)
                .set("player", player)
                .set("force", force);
    }
}
