package net.hypixel.network.packet.party.response;

import lombok.AllArgsConstructor;
import net.hypixel.network.base.connection.ConnResponse;
import net.hypixel.network.packet.PacketInfo;
import net.hypixel.network.packet.party.PartyPlayerInfo;
import net.ultragrav.serializer.JsonMeta;

@AllArgsConstructor
@PacketInfo(name = "party_invite_response")
public class ResponsePartyInvite extends ConnResponse {
    public PartyInviteResult result;
    public PartyPlayerInfo player;
    public boolean created = false;

    public ResponsePartyInvite(JsonMeta meta) {
        this.result = meta.get("result");
        this.player = meta.get("player");
        this.created = meta.get("created");
    }

    @Override
    public JsonMeta serialize() {
        return new JsonMeta()
                .set("result", result)
                .set("player", player)
                .set("created", created);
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
