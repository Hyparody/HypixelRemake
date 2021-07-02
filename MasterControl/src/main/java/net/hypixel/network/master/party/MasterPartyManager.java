package net.hypixel.network.master.party;

import net.hypixel.network.api.priv.party.ManagedParty;
import net.hypixel.network.api.priv.party.PartyManager;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.locks.ReentrantLock;

public class MasterPartyManager extends PartyManager<ManagedParty> {

    private final ReentrantLock lock = new ReentrantLock(true);
    private final Map<UUID, ManagedParty> playerToParty = new HashMap<>();

    public ManagedParty getParty(UUID player) {
        lock.lock();
        try {
            return playerToParty.get(player);
        } finally {
            lock.unlock();
        }
    }

    /**
     * Add a player to a net.hypixel.network.master.party
     */
    public void setPlayerParty(UUID player, ManagedParty party) {
        if (party != null) { //Add
            party.getLock().lock();
            party.players.add(player);
            party.getLock().unlock();
        } else { //Remove if existing
            ManagedParty current = getParty(player);
            if(current != null) {
                current.getLock().lock();
                current.players.remove(player);
                current.getLock().unlock();
            }
        }
        lock.lock();
        try {
            if (party != null) {
                playerToParty.put(player, party);
            } else {
                playerToParty.remove(player);
            }
        } finally {
            lock.unlock();
        }
    }

    /**
     * Create a net.hypixel.network.master.party
     */
    public ManagedParty createParty(UUID initialPlayer) {
        ManagedParty party = new ManagedParty(this);
        setPlayerParty(initialPlayer, party);
        return party;
    }
}
