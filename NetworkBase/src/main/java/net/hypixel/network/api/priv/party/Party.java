package net.hypixel.network.api.priv.party;

import net.ultragrav.serializer.JsonMeta;

import java.util.*;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Superclass for ManagedParty and possibly CachedParty in the future
 */
public abstract class Party {
    public Set<UUID> players = new HashSet<>();
    private ReentrantLock lock = new ReentrantLock(true);

    public ReentrantLock getLock() {
        return lock;
    }

    public List<UUID> getPlayers() {
        lock.lock();
        try {
            return new ArrayList<>(players);
        } finally {
            lock.unlock();
        }
    }

    /**
     * Add a player to this net.hypixel.network.master.party.
     */
    public abstract void addPlayer(UUID player);
    /**
     * Remove a player from this net.hypixel.network.master.party.
     */
    public abstract void removePlayer(UUID player);

    public abstract JsonMeta toJsonMeta();
}
