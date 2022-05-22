package net.hypixel.network.packet.party.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.packet.PacketInfo;
import net.ultragrav.serializer.JsonMeta;

import java.util.UUID;

@PacketInfo(name = "party_invite")
public class RequestPartyInvite extends ConnRequest {

    public UUID partyId; //May be null (inviter party will be used)
    public UUID inviter;
    public UUID player;
    public boolean createParty = false;

    public RequestPartyInvite(UUID partyId, UUID inviter, UUID player) {
        this.partyId = partyId;
        this.player = player;
        this.inviter = inviter;
    }

    public RequestPartyInvite(UUID partyId, UUID inviter, UUID player, boolean createParty) {
        this.partyId = partyId;
        this.inviter = inviter;
        this.player = player;
        this.createParty = createParty;
    }

    public RequestPartyInvite(JsonMeta meta) {
        this.partyId = meta.get("party_id");
        this.player = meta.get("player_id");
        this.inviter = meta.get("inviter_id");
        this.createParty = meta.get("create_party");
    }

    @Override
    public JsonMeta serialize() {
        return new JsonMeta()
                .set("party_id", partyId)
                .set("player_id", player)
                .set("inviter_id", inviter)
                .set("create_party", createParty);
    }
}
