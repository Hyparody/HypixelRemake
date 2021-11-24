package net.hypixel.network.packet.party.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.packet.PacketInfo;
import net.hypixel.player.BasePlayerInfo;
import net.ultragrav.serializer.JsonMeta;

//Proxy -> master
@PacketInfo(name = "party_leave_notice")
public class RequestPartyLeaveNotice extends ConnRequest {
    public BasePlayerInfo player;
    public BasePlayerInfo initiator;
    public boolean kick;

    public String playerDisplayName;
    public String initiatorDisplayName;

    public RequestPartyLeaveNotice(BasePlayerInfo player, BasePlayerInfo initiator, boolean kick) {
        this.player = player;
        this.initiator = initiator;
        this.kick = kick;
    }

    public RequestPartyLeaveNotice(JsonMeta meta) {
        this.player = meta.get("player");
        this.initiator = meta.get("initiator");
        this.kick = meta.get("kick");
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = new JsonMeta();
        meta.set("player", player);
        meta.set("initiator", initiator);
        meta.set("kick", kick);
        return meta;
    }
}
