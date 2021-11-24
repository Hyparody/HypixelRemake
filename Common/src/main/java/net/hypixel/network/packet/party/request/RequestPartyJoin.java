package net.hypixel.network.packet.party.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.packet.PacketInfo;
import net.ultragrav.serializer.JsonMeta;

import java.util.UUID;

//Proxy -> master
@PacketInfo(name = "party_join")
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

    public RequestPartyJoin(JsonMeta meta) {
        this.partyIdentifier = meta.get("party_id");
        this.player = meta.get("player_id");
        this.force = meta.get("force");
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = new JsonMeta();
        meta.set("party_id", partyIdentifier);
        meta.set("player_id", player);
        meta.set("force", force);
        return meta;
    }
}
