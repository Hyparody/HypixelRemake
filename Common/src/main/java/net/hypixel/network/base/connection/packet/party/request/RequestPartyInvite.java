package net.hypixel.network.base.connection.packet.party.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.ultragrav.serializer.Meta;

import java.util.UUID;

public class RequestPartyInvite extends ConnRequest {

    public UUID partyId;
    public UUID inviter;
    public UUID player;

    public RequestPartyInvite(UUID partyId, UUID inviter, UUID player) {
        this.partyId = partyId;
        this.player = player;
        this.inviter = inviter;
    }

    public RequestPartyInvite(Meta meta) {
        this.partyId = meta.get("party_id");
        this.player = meta.get("player_id");
        this.inviter = meta.get("inviter_id");
    }

    @Override
    public Meta serialize() {
        Meta meta = new Meta();
        meta.set("party_id", partyId);
        meta.set("player_id", player);
        meta.set("inviter_id", inviter);
        return meta;
    }
}
