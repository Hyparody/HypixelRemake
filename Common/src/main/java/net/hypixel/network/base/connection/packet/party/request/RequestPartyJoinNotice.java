package net.hypixel.network.base.connection.packet.party.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.ultragrav.serializer.Meta;

import java.util.UUID;

//Proxy -> master & master -> proxy
public class RequestPartyJoinNotice extends ConnRequest {

    public UUID partyId;
    public UUID player;
    public String playerDisplayName;
    public boolean force;

    public RequestPartyJoinNotice(UUID partyId, UUID player, String playerDisplayName, boolean force) {
        this.partyId = partyId;
        this.player = player;
        this.playerDisplayName = playerDisplayName;
        this.force = force;
    }

    public RequestPartyJoinNotice(Meta meta) {
        this.partyId = meta.get("party_id");
        this.player = meta.get("player_id");
        this.force = meta.get("force");
        this.playerDisplayName = meta.get("player_dn");
    }

    @Override
    public Meta serialize() {
        Meta meta = new Meta();
        meta.set("party_id", partyId);
        meta.set("player_id", player);
        meta.set("force", force);
        meta.set("player_dn", playerDisplayName);
        return meta;
    }
}
