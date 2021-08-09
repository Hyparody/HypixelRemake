package net.hypixel.network.api.priv.party;

import net.ultragrav.serializer.JsonMeta;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class ManagedParty extends Party {
    public final PartyManager<? extends ManagedParty> manager;

    private volatile UUID id = UUID.randomUUID();
    public final Map<UUID, Long> invites = new ConcurrentHashMap<>(); //Player -> Time invited (current time millis)

    public ManagedParty(PartyManager<? extends ManagedParty> manager) {
        this.manager = manager;
    }

    /**
     * Add a player to this party. Calls manager.setPlayerParty(player, this).
     */
    @Override
    public void addPlayer(UUID player) {
        manager.setPlayerParty(player, this);
    }

    @Override
    public void removePlayer(UUID player) {
        manager.setPlayerParty(player, null);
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
        meta.set("players", this.players);
        meta.set("id", id);
        return meta;
    }
}
