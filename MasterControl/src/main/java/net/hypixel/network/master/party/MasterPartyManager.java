package net.hypixel.network.master.party;


import net.hypixel.network.api.priv.party.ManagedParty;
import net.hypixel.network.api.priv.party.PartyManager;
import net.hypixel.network.api.priv.party.PartyMember;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.locks.ReentrantLock;

public class MasterPartyManager extends PartyManager<ManagedParty> {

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

    @Override
    public ManagedParty byId(UUID party) {
        lock.lock();
        try {
            return idToParty.get(party);
        } finally {
            lock.unlock();
        }
    }

    /**
     * Add a player to a party
     */
    public void setPlayerParty(PartyMember player, ManagedParty party) {
        if (party != null) { //Add
            party.getLock().lock();
            party.players.add(player);
            party.getLock().unlock();
        } else { //Remove if existing
            ManagedParty current = byPlayer(player.id);
            if(current != null) {
                current.getLock().lock();
                current.players.remove(player);
                current.getLock().unlock();
            }
        }
        lock.lock();
        try {
            if (party != null) {
                playerToParty.put(player.id, party);
                idToParty.putIfAbsent(party.getId(), party);
            } else {
                playerToParty.remove(player.id);
            }
        } finally {
            lock.unlock();
        }
    }

    /**
     * Create a party
     */
    public ManagedParty createParty(PartyMember initialPlayer) {
        ManagedParty party = new ManagedParty(this);
        setPlayerParty(initialPlayer, party);
        return party;
    }

    //TODO request handling
}
