package net.hypixel.network.api.priv.party;

import net.ultragrav.serializer.JsonMeta;

import java.util.UUID;

public class CachedParty extends Party {

    private volatile UUID id = UUID.randomUUID();

    public CachedParty() {};
    public CachedParty(JsonMeta meta) {
        this.players.putAll(meta.get("players"));
        this.id = meta.get("id");
    }
    @Override
    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    @Override
    public JsonMeta toJsonMeta() {
        JsonMeta meta = new JsonMeta();
        meta.set("players", getPlayers());
        meta.set("id", id);
        return meta;
    }
}
