package net.hypixel.network.packet.party.request;

import lombok.AllArgsConstructor;
import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.packet.PacketInfo;
import net.ultragrav.serializer.JsonMeta;

import java.util.UUID;

@AllArgsConstructor
@PacketInfo(name = "party_invite_notice")
public class RequestPartyInviteNotice extends ConnRequest {
    public UUID partyId;
    public String inviterName;
    public String inviterDisplayName;
    public UUID player;
    public String playerName;
    public String playerDisplayName;

    public RequestPartyInviteNotice(JsonMeta meta) {
        this.partyId = meta.get("party_id");
        this.inviterName = meta.get("inviter_name");
        this.inviterDisplayName = meta.get("inviter_display_name");
        this.player = meta.get("player_id");
        this.playerName = meta.get("player_name");
        this.playerDisplayName = meta.get("player_display_name");
    }

    @Override
    public JsonMeta serialize() {
        return new JsonMeta()
                .set("party_id", partyId)
                .set("inviter_name", inviterName)
                .set("inviter_display_name", inviterDisplayName)
                .set("player_id", player)
                .set("player_name", playerName)
                .set("player_display_name", playerDisplayName);
    }
}
