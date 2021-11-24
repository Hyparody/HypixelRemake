package net.hypixel.network.packet.party.response;

import net.hypixel.network.base.connection.ConnResponse;
import net.hypixel.network.packet.PacketInfo;
import net.ultragrav.serializer.JsonMeta;

@PacketInfo(name = "party_create_response")
public class ResponseCreateParty extends ConnResponse {

    public CreatePartyResult result;

    public ResponseCreateParty(CreatePartyResult result) {
        this.result = result;
    }

    public ResponseCreateParty(JsonMeta meta) {
        this.result = meta.get("result");
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = new JsonMeta();
        meta.set("result", result);
        return meta;
    }

    public enum CreatePartyResult {
        SUCCESS, ALREADY_IN_PARTY, FAILURE
    }
}
