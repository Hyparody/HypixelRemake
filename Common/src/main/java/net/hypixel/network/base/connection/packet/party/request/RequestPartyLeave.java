package net.hypixel.network.base.connection.packet.party.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.ultragrav.serializer.Meta;

import java.util.UUID;

//Dual use: instance -> master and master -> instance
public class RequestPartyLeave extends ConnRequest {
    public UUID player;
    public UUID initiator;
    public boolean kick;

    public RequestPartyLeave(UUID player, UUID initiator, boolean kick) {
        this.player = player;
        this.initiator = initiator;
        this.kick = kick;
    }

    public RequestPartyLeave(Meta meta) {
        this.player = meta.get("player");
        this.initiator = meta.get("initiator");
        this.kick = meta.get("kick");
    }

    @Override
    public Meta getData() {
        Meta meta = new Meta();
        meta.set("player", player);
        meta.set("initiator", initiator);
        meta.set("kick", kick);
        return meta;
    }
}
