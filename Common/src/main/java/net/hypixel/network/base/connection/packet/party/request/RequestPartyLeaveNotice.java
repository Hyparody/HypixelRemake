package net.hypixel.network.base.connection.packet.party.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.hypixel.network.base.player.BasePlayerInfo;
import net.ultragrav.serializer.Meta;

//Proxy -> master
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

    public RequestPartyLeaveNotice(Meta meta) {
        this.player = meta.get("player");
        this.initiator = meta.get("initiator");
        this.kick = meta.get("kick");
    }

    @Override
    public Meta serialize() {
        Meta meta = new Meta();
        meta.set("player", player);
        meta.set("initiator", initiator);
        meta.set("kick", kick);
        return meta;
    }
}
