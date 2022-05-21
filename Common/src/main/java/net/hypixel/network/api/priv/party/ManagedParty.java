package net.hypixel.network.api.priv.party;

import net.hypixel.player.HypixelPlayerManager;
import net.ultragrav.serializer.JsonMeta;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class ManagedParty extends Party {
    public final PartyManager manager;

    private volatile UUID id = UUID.randomUUID();
    public final Map<UUID, Long> invites = new ConcurrentHashMap<>(); //Player -> Time invited (current time millis)

    public ManagedParty(PartyManager manager) {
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

    public int size() {
        return players.size();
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
        return new JsonMeta()
                .set("players", this.players)
                .set("id", id);
    }
}
