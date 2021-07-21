package net.hypixel.network.base.connection.packet.party.response;

import net.hypixel.network.base.connection.ConnResponse;
import net.ultragrav.serializer.Meta;

public class ResponsePartyInvite extends ConnResponse {

    public PartyInviteResult result;

    public ResponsePartyInvite(PartyInviteResult result) {
        this.result = result;
    }

    public ResponsePartyInvite(Meta meta) {
        this.result = meta.get("result");
    }

    @Override
    public Meta serialize() {
        Meta meta = new Meta();
        meta.set("result", result);
        return meta;
    }

    public enum PartyInviteResult {
        SUCCESS, ALREADY_IN_PARTY, ALREADY_INVITED, INVALID_PARTY, INVALID_PLAYER, FAILURE
    }
}
