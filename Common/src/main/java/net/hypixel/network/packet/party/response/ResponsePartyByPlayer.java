package net.hypixel.network.packet.party.response;

import net.hypixel.network.api.priv.party.CachedParty;
import net.hypixel.network.api.priv.party.Party;
import net.hypixel.network.base.connection.ConnResponse;
import net.hypixel.network.packet.PacketInfo;
import net.ultragrav.serializer.JsonMeta;

@PacketInfo(name = "party_by_player_response")
public class ResponsePartyByPlayer extends ConnResponse {
    public Party party;

    public ResponsePartyByPlayer(Party party) {
        this.party = party;
    }

    public ResponsePartyByPlayer(JsonMeta meta) {
        if (meta.get("party") != null)
            this.party = new CachedParty(meta.get("party"));
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = new JsonMeta();
        if (party != null)
            meta.set("party", party.toJsonMeta());
        return meta;
    }
}
