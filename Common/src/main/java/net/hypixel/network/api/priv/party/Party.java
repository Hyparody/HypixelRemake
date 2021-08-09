package net.hypixel.network.api.priv.party;

import net.ultragrav.serializer.GravSerializer;
import net.ultragrav.serializer.JsonMeta;

import java.util.*;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Superclass for ManagedParty and possibly CachedParty in the future
 */
public abstract class Party {
    public Set<UUID> players = new HashSet<>();
    public final ReentrantLock lock = new ReentrantLock(true);

    public ReentrantLock getLock() {
        return lock;
    }

    public abstract List<UUID> getModerators();

    public List<UUID> getPlayers() {
        lock.lock();
        try {
            return new ArrayList<>(players);
        } finally {
            lock.unlock();
        }
    }

    /**
     * Add a player to this party.
     */
    public abstract void addPlayer(UUID player);
    /**
     * Remove a player from this party.
     */
    public abstract void removePlayer(UUID player);

    public abstract UUID getId();

    public abstract JsonMeta toJsonMeta();
}
