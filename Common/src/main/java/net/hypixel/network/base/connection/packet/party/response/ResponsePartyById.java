package net.hypixel.network.base.connection.packet.party.response;

import net.hypixel.network.api.priv.party.CachedParty;
import net.hypixel.network.api.priv.party.Party;
import net.hypixel.network.base.connection.ConnResponse;
import net.ultragrav.serializer.Meta;

public class ResponsePartyById extends ConnResponse {
    public Party party;

    public ResponsePartyById(Party party) {
        this.party = party;
    }

    public ResponsePartyById(Meta meta) {
        if (meta.get("party") != null)
            this.party = new CachedParty(meta.get("party"));
    }

    @Override
    public Meta serialize() {
        Meta meta = new Meta();
        if (party != null)
            meta.set("party", party.toJsonMeta());
        return meta;
    }
}
