package net.hypixel.network.base.connection.packet.party.response;

import net.hypixel.network.base.connection.ConnResponse;
import net.ultragrav.serializer.Meta;

public class ResponsePartyJoin extends ConnResponse {

    public PartyJoinResult result;

    public ResponsePartyJoin(PartyJoinResult result) {
        this.result = result;
    }

    public ResponsePartyJoin(Meta meta) {
        this.result = meta.get("result");
    }

    @Override
    public Meta serialize() {
        Meta meta = new Meta();
        meta.set("result", result);
        return meta;
    }

    public enum PartyJoinResult {
        SUCCESS, NOT_INVITED, ALREADY_IN_PARTY, INVALID_PARTY, FAILURE
    }
}
