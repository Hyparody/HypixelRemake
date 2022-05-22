package net.hypixel.network.packet.party.request;

import lombok.AllArgsConstructor;
import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.packet.PacketInfo;
import net.hypixel.network.packet.party.PartyPlayerInfo;
import net.hypixel.player.BasePlayerInfo;
import net.ultragrav.serializer.JsonMeta;

//Master -> proxy
@AllArgsConstructor
@PacketInfo(name = "party_leave_notice")
public class RequestPartyLeaveNotice extends ConnRequest {
    public PartyPlayerInfo player;
    public PartyPlayerInfo initiator;
    public boolean kick;

    public RequestPartyLeaveNotice(JsonMeta meta) {
        this.player = meta.get("player");
        this.initiator = meta.get("initiator");
        this.kick = meta.get("kick");
    }

    @Override
    public JsonMeta serialize() {
        return new JsonMeta()
                .set("player", player)
                .set("initiator", initiator)
                .set("kick", kick);
    }
}
