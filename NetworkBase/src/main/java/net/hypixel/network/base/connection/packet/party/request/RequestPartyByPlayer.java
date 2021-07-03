package net.hypixel.network.base.connection.packet.party.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.ultragrav.serializer.Meta;

import java.util.UUID;

public class RequestPartyByPlayer extends ConnRequest {

    private UUID player;

    public RequestPartyByPlayer(UUID player) {
        this.player = player;
    }

    public RequestPartyByPlayer(Meta meta) {
        this.player = meta.get("player");
    }

    public UUID getPlayer() {
        return player;
    }

    public void setPlayer(UUID player) {
        this.player = player;
    }

    @Override
    public Meta getData() {
        Meta meta = new Meta();
        meta.set("player", player);
        return meta;
    }
}
