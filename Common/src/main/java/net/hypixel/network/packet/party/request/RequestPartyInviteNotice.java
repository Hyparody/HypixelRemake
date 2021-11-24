package net.hypixel.network.packet.party.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.packet.PacketInfo;
import net.ultragrav.serializer.JsonMeta;

import java.util.UUID;

@PacketInfo(name = "party_invite_notice")
public class RequestPartyInviteNotice extends ConnRequest {

    public String inviterDisplayName;
    public UUID player;
    public String playerName;
    public String playerDisplayName;

    public RequestPartyInviteNotice(String inviterDisplayName, UUID player, String playerName, String playerDisplayName) {
        this.inviterDisplayName = inviterDisplayName;
        this.player = player;
        this.playerName = playerName;
        this.playerDisplayName = playerDisplayName;
    }

    public RequestPartyInviteNotice(JsonMeta meta) {
        this.inviterDisplayName = meta.get("inviter_display_name");
        this.player = meta.get("player_id");
        this.playerName = meta.get("player_name");
        this.playerDisplayName = meta.get("player_display_name");
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = new JsonMeta();
        meta.set("inviter_display_name", inviterDisplayName);
        meta.set("player_id", player);
        meta.set("player_name", playerName);
        meta.set("player_display_name", playerDisplayName);
        return meta;
    }
}
