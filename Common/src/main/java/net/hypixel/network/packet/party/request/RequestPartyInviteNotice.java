package net.hypixel.network.packet.party.request;

import lombok.AllArgsConstructor;
import net.hypixel.network.api.priv.party.Party;
import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.packet.PacketInfo;
import net.hypixel.network.packet.party.PartyPlayerInfo;
import net.ultragrav.serializer.JsonMeta;

import java.util.UUID;

@AllArgsConstructor
@PacketInfo(name = "party_invite_notice")
public class RequestPartyInviteNotice extends ConnRequest {
    public UUID partyId;
    public PartyPlayerInfo inviter;
    public PartyPlayerInfo player;

    public RequestPartyInviteNotice(JsonMeta meta) {
        this.partyId = meta.get("party_id");
        this.inviter = meta.get("inviter");
        this.player = meta.get("player");
    }

    @Override
    public JsonMeta serialize() {
        return new JsonMeta()
                .set("party_id", partyId)
                .set("inviter", inviter)
                .set("player", player);
    }
}
