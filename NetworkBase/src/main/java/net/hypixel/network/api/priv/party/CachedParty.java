package net.hypixel.network.api.priv.party;

import net.ultragrav.serializer.JsonMeta;

import java.util.List;
import java.util.UUID;

public class CachedParty extends Party {

    public CachedParty() {};
    public CachedParty(JsonMeta meta) {
        List<UUID> players = meta.get("players");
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
    public JsonMeta toJsonMeta() {
        JsonMeta meta = new JsonMeta();
        List<UUID> players = getPlayers(); //Makes a copy
        meta.set("players", players);
        return meta;
    }
}
