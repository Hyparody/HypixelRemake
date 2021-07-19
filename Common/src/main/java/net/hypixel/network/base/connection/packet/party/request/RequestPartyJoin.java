package net.hypixel.network.base.connection.packet.party.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.ultragrav.serializer.Meta;

import java.util.UUID;

//Dual use: instance -> master and master -> instance
public class RequestPartyJoin extends ConnRequest {

    public UUID partyId;
    public UUID player;
    public boolean force;

    public RequestPartyJoin(UUID partyId, UUID player, boolean force) {
        this.partyId = partyId;
        this.player = player;
    }

    public RequestPartyJoin(Meta meta) {
        this.partyId = meta.get("party_id");
        this.player = meta.get("player_id");
        this.force = meta.get("force");
    }

    @Override
    public Meta getData() {
        Meta meta = new Meta();
        meta.set("party_id", partyId);
        meta.set("player_id", player);
        meta.set("force", force);
        return meta;
    }
}
