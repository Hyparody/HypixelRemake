package net.hypixel.network.base.connection.packet.party.response;

import net.hypixel.network.base.connection.ConnResponse;
import net.ultragrav.serializer.Meta;

public class ResponseCreateParty extends ConnResponse {

    public CreatePartyResult result;

    public ResponseCreateParty(CreatePartyResult result) {
        this.result = result;
    }

    public ResponseCreateParty(Meta meta) {
        this.result = meta.get("result");
    }

    @Override
    public Meta serialize() {
        Meta meta = new Meta();
        meta.set("result", result);
        return meta;
    }

    public enum CreatePartyResult {
        SUCCESS, ALREADY_IN_PARTY, FAILURE
    }
}
