package net.hypixel.network.api.priv.party;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.locks.ReentrantLock;

public abstract class PartyManager {

    private final ReentrantLock lock = new ReentrantLock(true);
    private final Map<UUID, ManagedParty> playerToParty = new HashMap<>();
    private final Map<UUID, ManagedParty> idToParty = new HashMap<>();

    public ReentrantLock getLock() {
        return lock;
    }

    public ManagedParty byPlayer(UUID player) {
        lock.lock();
        try {
            return playerToParty.get(player);
        } finally {
            lock.unlock();
        }
    }

    public ManagedParty byId(UUID party) {
        lock.lock();
        try {
            return idToParty.get(party);
        } finally {
            lock.unlock();
        }
    }

    public boolean setPlayerPartyWeak(UUID player, ManagedParty party) {
        lock.lock();
        try {
            ManagedParty current = byPlayer(player);
            if (current == null)
                return false;
            setPlayerParty(player, party);
        } finally {
            lock.unlock();
        }
        return true;
    }

    /**
     * Add a player to a party
     *
     * @return The previous party of the player.
     */
    public ManagedParty setPlayerParty(UUID player, ManagedParty party) {
        lock.lock(); // This is the this.lock I'm referring to
        try {
            ManagedParty current = byPlayer(player);

            if (current == party)
                return current;

            if (current != null) { //Remove if existing
                current.getLock().lock();
                current.players.remove(player);
                if (current.players.size() == 0) {
                    idToParty.remove(current.getId());
                }
                current.getLock().unlock();
            }
            if (party != null) { //Add
                party.getLock().lock();
                party.players.put(player, new Party.Member(player));
                if (party.players.size() == 1) {
                    party.players.get(player).title = Party.Title.LEADER;
                }
                party.getLock().unlock();
            }

            if (party != null) {
                playerToParty.put(player, party);
                idToParty.putIfAbsent(party.getId(), party);
            } else {
                playerToParty.remove(player);
            }
            return current;
        } finally {
            lock.unlock();
        }
    }

    public ManagedParty getOrCreateParty(UUID player) {
        lock.lock();
        ManagedParty party = byPlayer(player);
        if (party == null) party = createParty(player);
        lock.unlock();
        return party;
    }

    /**
     * Create a new party.
     *
     * @return The new party, or null if the player is already in a party
     */
    public ManagedParty createParty(UUID initialPlayer) {
        lock.lock();
        if (playerToParty.containsKey(initialPlayer)) {
            lock.unlock();
            return null;
        }
        ManagedParty party = getNewParty();
        setPlayerParty(initialPlayer, party);
        lock.unlock();
        return party;
    }

    protected abstract ManagedParty getNewParty();
}
