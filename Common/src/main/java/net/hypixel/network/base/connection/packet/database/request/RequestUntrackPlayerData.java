package net.hypixel.network.base.connection.packet.database.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.ultragrav.serializer.Meta;

import java.util.UUID;

public class RequestUntrackPlayerData extends ConnRequest {
    public UUID player;

    public RequestUntrackPlayerData(UUID player) {
        this.player = player;
    }

    public RequestUntrackPlayerData(Meta meta) {
        this.player = meta.get("player");
    }

    @Override
    public Meta serialize() {
        Meta meta = new Meta();
        meta.set("player", player);
        return meta;
    }
}
