package net.hypixel.network.base.connection.packet.party.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.ultragrav.serializer.Meta;

import java.util.UUID;

//Proxy -> master
public class RequestPartyLeaveNotice extends ConnRequest {
    public UUID player;
    public UUID initiator;
    public boolean kick;

    public String playerDisplayName;
    public String initiatorDisplayName;

    public RequestPartyLeaveNotice(UUID player, String playerDisplayName, UUID initiator, String initiatorDisplayName, boolean kick) {
        this.player = player;
        this.playerDisplayName = playerDisplayName;
        this.initiator = initiator;
        this.initiatorDisplayName = initiatorDisplayName;
        this.kick = kick;
    }

    public RequestPartyLeaveNotice(Meta meta) {
        this.player = meta.get("player");
        this.playerDisplayName = meta.get("player_dn");
        this.initiator = meta.get("initiator");
        this.initiatorDisplayName = meta.get("initiator_dn");
        this.kick = meta.get("kick");
    }

    @Override
    public Meta serialize() {
        Meta meta = new Meta();
        meta.set("player", player);
        meta.set("player_dn", playerDisplayName);
        meta.set("initiator", initiator);
        meta.set("initiator_dn", initiatorDisplayName);
        meta.set("kick", kick);
        return meta;
    }
}
