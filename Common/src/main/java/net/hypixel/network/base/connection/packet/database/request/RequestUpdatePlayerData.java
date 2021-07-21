package net.hypixel.network.base.connection.packet.database.request;

import net.hypixel.network.base.connection.ConnRequest;
import net.ultragrav.serializer.JsonMeta;
import net.ultragrav.serializer.Meta;

import java.util.UUID;

public class RequestUpdatePlayerData extends ConnRequest {

    public UUID player;
    public JsonMeta reduced;

    public RequestUpdatePlayerData(UUID player, JsonMeta reduced) {
        this.player = player;
        this.reduced = reduced;
    }

    public RequestUpdatePlayerData(Meta meta) {
        this.player = meta.get("player");
        this.reduced = meta.get("edits");
    }

    @Override
    public Meta serialize() {
        Meta meta = new Meta();
        meta.set("player", player);
        meta.set("edits", reduced);
        return meta;
    }
}
