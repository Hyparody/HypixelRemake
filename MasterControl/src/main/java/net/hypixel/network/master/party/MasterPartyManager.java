package net.hypixel.network.master.party;


import net.hypixel.network.api.priv.party.ManagedParty;
import net.hypixel.network.api.priv.party.Party;
import net.hypixel.network.api.priv.party.PartyManager;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.locks.ReentrantLock;

public class MasterPartyManager extends PartyManager<ManagedParty> {

    private final ReentrantLock lock = new ReentrantLock(true);
    private final Map<UUID, ManagedParty> playerToParty = new HashMap<>();
    private final Map<UUID, ManagedParty> idToParty = new HashMap<>();
    private final PartyRequestHandler requestHandler = new PartyRequestHandler();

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

    @Override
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
            if(current == null)
                return false;
            setPlayerParty(player, party);
        } finally {
            lock.unlock();
        }
        return true;
    }

    /**
     * Add a player to a party
     */
    public ManagedParty setPlayerParty(UUID player, ManagedParty party) {
        lock.lock(); // This is the this.lock I'm referring to
        try {
            ManagedParty current = byPlayer(player);
            if(current != null) { //Remove if existing
                current.getLock().lock();
                current.players.remove(player);
                current.getLock().unlock();
            }
            if (party != null) { //Add
                party.getLock().lock();
                party.players.put(player, new Party.Member(player));
                if(party.players.size() == 1) {
                    party.players.get(player).title = Party.Title.LEADER; //If they're the only one, they are the leader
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

    @Override
    public ManagedParty getOrCreateParty(UUID player) {
        lock.lock();
        ManagedParty party = byPlayer(player);
        if(party == null) party = createParty(player);
        lock.unlock();
        return party;
    }

    /**
     * Create a new party.
     * @return The new party, or null if the player is already in a party
     */
    public ManagedParty createParty(UUID initialPlayer) {
        lock.lock();
        if(playerToParty.containsKey(initialPlayer)) {
            lock.unlock();
            return null;
        }
        ManagedParty party = new ManagedParty(this);
        setPlayerParty(initialPlayer, party);
        lock.unlock();
        return party;
    }
}
