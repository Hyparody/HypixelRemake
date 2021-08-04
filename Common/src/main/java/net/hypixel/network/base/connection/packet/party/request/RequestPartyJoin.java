package net.hypixel.network.base.connection.packet.party.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.ultragrav.serializer.Meta;

import java.util.UUID;

//Proxy -> master
public class RequestPartyJoin extends ConnRequest {

    public UUID partyIdentifier;
    public UUID player;
    public boolean force;

    /**
     * @param partyIdentifier Either the id of the party, or the id of a player in the party
     */
    public RequestPartyJoin(UUID partyIdentifier, UUID player, boolean force) {
        this.partyIdentifier = partyIdentifier;
        this.player = player;
        this.force = force;
    }

    public RequestPartyJoin(Meta meta) {
        this.partyIdentifier = meta.get("party_id");
        this.player = meta.get("player_id");
        this.force = meta.get("force");
    }

    @Override
    public Meta serialize() {
        Meta meta = new Meta();
        meta.set("party_id", partyIdentifier);
        meta.set("player_id", player);
        meta.set("force", force);
        return meta;
    }
}
