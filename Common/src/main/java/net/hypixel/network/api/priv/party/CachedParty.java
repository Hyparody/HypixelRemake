package net.hypixel.network.api.priv.party;

import net.ultragrav.serializer.JsonMeta;

import java.util.List;
import java.util.UUID;

public class CachedParty extends Party {

    private volatile UUID id = UUID.randomUUID();

    public CachedParty() {};
    public CachedParty(JsonMeta meta) {
        List<UUID> players = meta.get("players");
        this.id = meta.get("id");
        players.forEach(this::addPlayer);
    }

    @Override
    public void addPlayer(UUID player) {
        getLock().lock();
        players.add(player);
        getLock().unlock();
    }

    @Override
    public void removePlayer(UUID player) {
        getLock().lock();
        players.remove(player);
        getLock().unlock();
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
