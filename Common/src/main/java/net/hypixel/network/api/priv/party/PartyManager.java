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

    /**
     * Gets the party that the player is in.
     *
     * @param player The player to get the party of.
     * @return The party that the player is in, or null if they are not in a party.
     */
    public ManagedParty byPlayer(UUID player) {
        lock.lock();
        try {
            return playerToParty.get(player);
        } finally {
            lock.unlock();
        }
    }

    /**
     * Gets the party with the given id.
     *
     * @param party The id of the party to get.
     * @return The party with the given id, or null if no party has that id.
     */
    public ManagedParty byId(UUID party) {
        lock.lock();
        try {
            return idToParty.get(party);
        } finally {
            lock.unlock();
        }
    }

    /**
     * Sets the party that the player is in.
     *
     * @param player The player to set the party of.
     * @param party  The party to set the player to.
     * @return True if the player was added to party, false otherwise.
     */
    public boolean setPlayerPartyWeak(UUID player, ManagedParty party) {
        lock.lock();
        try {
            ManagedParty current = byPlayer(player);
            if (current != null)
                return false;
            setPlayerParty(player, party);
        } finally {
            lock.unlock();
        }
        return true;
    }

    /**
     * Sets the party that the player is in.
     *
     * @param player The player to set the party of.
     * @param party  The party to set the player to.
     * @return The party that the player was in, or null if they were not in a party.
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

    /**
     * Gets the party that the player is in, or creates a new party if they are not in one.
     *
     * @param player The player to get the party of.
     * @return The party that the player is in, or null if they are not in a party.
     */
    public ManagedParty getOrCreateParty(UUID player) {
        lock.lock();
        ManagedParty party = byPlayer(player);
        if (party == null) party = createParty(player);
        lock.unlock();
        return party;
    }

    /**
     * Creates a new party with the given player as the leader.
     *
     * @param initialPlayer The player to make the leader of the new party.
     * @return The new party or null if the player is already in a party.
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
