package net.hypixel.network.packet.party.response;

import net.hypixel.network.base.connection.ConnResponse;
import net.hypixel.network.packet.PacketInfo;
import net.ultragrav.serializer.JsonMeta;

@PacketInfo(name = "party_join_response")
public class ResponsePartyJoin extends ConnResponse {

    public PartyJoinResult result;

    public ResponsePartyJoin(PartyJoinResult result) {
        this.result = result;
    }

    public ResponsePartyJoin(JsonMeta meta) {
        this.result = meta.get("result");
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = new JsonMeta();
        meta.set("result", result);
        return meta;
    }

    public enum PartyJoinResult {
        SUCCESS, NOT_INVITED, ALREADY_IN_PARTY, INVALID_PARTY, FAILURE
    }
}
