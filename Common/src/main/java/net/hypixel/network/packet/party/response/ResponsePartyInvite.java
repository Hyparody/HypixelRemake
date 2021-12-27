package net.hypixel.network.packet.party.response;

import net.hypixel.network.base.connection.ConnResponse;
import net.hypixel.network.packet.PacketInfo;
import net.ultragrav.serializer.JsonMeta;

@PacketInfo(name = "party_invite_response")
public class ResponsePartyInvite extends ConnResponse {
    public PartyInviteResult result;
    public boolean created = false;

    public ResponsePartyInvite(PartyInviteResult result, boolean created) {
        this.result = result;
        this.created = created;
    }

    public ResponsePartyInvite(JsonMeta meta) {
        this.result = meta.get("result");
        this.created = meta.get("created");
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = new JsonMeta();
        meta.set("result", result);
        meta.set("created", created);
        return meta;
    }

    public enum PartyInviteResult {
        SUCCESS,
//        ALREADY_IN_PARTY, We don't have this error on hypixel as it is a massive privacy issue
        ALREADY_INVITED,
        INVALID_PARTY,
        INVALID_PLAYER,
        FAILURE
    }
}
